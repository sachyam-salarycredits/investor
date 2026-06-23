package com.monexo.serviceimpl;

import java.text.SimpleDateFormat;
import java.time.Period;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import com.amazonaws.services.cognitoidp.model.HttpHeader;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.enm.OrderStatus;
import com.monexo.enm.PaymentTableName;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.CashfreeBankResponse;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.entity.ScreenState;
import com.monexo.entity.UserDetails;
import com.monexo.entity.pennydrop.PennyDropAPIResponse;
import com.monexo.entity.pennydrop.PennyDropPaymentResponse;
import com.monexo.entity.pennydrop.PennydropPaymentTransactionResponse;
import com.monexo.entity.pennydrop.PennydropResponseMessageBody;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.CashfreeBankResponseRepository;
import com.monexo.repository.PennyDropRepository;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;
import com.monexo.repository.ScreenStateRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.CashfreeBankVerifyAPIrequest;
import com.monexo.request.FlyyRequest;
import com.monexo.request.PennyDropAPIRequest;
import com.monexo.request.PennyDropRequest;
import com.monexo.request.PennydropMessageBody;
import com.monexo.request.PennydropMessageHeader;
import com.monexo.request.PennydropPaymentRequest;
import com.monexo.request.PennydropPaymentTransactionRequest;
import com.monexo.response.CashfreeBankVerifyDTO;
import com.monexo.response.CashfreeBankverifyResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.service.CashfreeBankVerificationService;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.SalesforceService;
import com.utility.Constants;

@Service
public class CashfreeBankVerificationServiceimpl implements CashfreeBankVerificationService {
	private static final Logger logger = LogManager.getLogger(CashfreeBankVerificationServiceimpl.class);
	
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private ScreenStateRepository screenStateRepository;

	@Autowired
	private BankDetailsSaveRepository bankSaveRepository;

	@Autowired
	private PennyDropRepository pennyDropRepository;
	
	@Autowired
	private SalesForceStatusRespectToTableService salesForceStatusRespectToService;
	@Autowired
	private SalesForceStatusRespectToTableRepository salesForceStatusRespectToTableRepository;

	@Autowired
	SalesforceService salesforceService;
	
	@Autowired
	private FlyyTriggerService flyyTriggerService;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;

	@Autowired
	private CommonService commonService;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	private CashfreeBankResponseRepository cashfreeBankRepository;
	
	@Autowired
	PennyDropServiceImpl pennyDropServiceImpl;
	
	@Value("${cashfree.bank-verify}")
	protected String bankverify_api;

	@Value("${serverDown.mail.to}")
	private String to;
	
	public ResponsePacket<Object> verifyBankAC(PennyDropRequest request){
		int validAccCount = 0;
		Date tempStartAt = null;
		Date tempEndAt = null;
		try {
			boolean b = false;

			
			String accountNum = request.getAccountNum();
			String bankName = request.getBankName();
			String branchName = request.getBranchName();
			String cid = request.getCid();
			String fullName = request.getFullName().replace("  ", " ");
			String ifscCode = request.getIfscCode();

			UserDetails userDetails = userDetailRepository.findByCustomerId(cid);
			logger.info("UserDetails :::: " + userDetails);

			if (userDetails == null) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.INVALID_CUSTOMER_ID);
			}
			
			//check customer do penny-drop previously and allow only 2 times in a week
			CashfreeBankResponse cashfreeBankResponse = cashfreeBankRepository.findByCustomerId(cid);
			logger.info("cashfreeBankResponse   "+cashfreeBankResponse);
			Integer tempValidCount = null;
//			
			if(null!=cashfreeBankResponse) {
				tempValidCount = cashfreeBankResponse.getValidCount();
				logger.info("tempValidCount-------------"+tempValidCount);
			    tempStartAt = cashfreeBankResponse.getStartsAt();
				tempEndAt = cashfreeBankResponse.getEndAt();
			}	
			
			if(tempValidCount !=null && cashfreeBankResponse!=null && tempValidCount == 2){
			    Period age = Period.between(commonService.convertToLocalDate(tempStartAt), commonService.convertToLocalDate(new Date()));
			    logger.info("age.getDays()--------------  "+age.getDays());
			    if(age.getDays()<=7) {
			    	return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
							"Your PAN name & bank account name don't match, and your verification attempts have exceeded"
							+ ". Please contact lend@monexo.co for assistance.");	
			    }
			}
			if(tempValidCount == null) {
				validAccCount = 0;
				cashfreeBankResponse = new CashfreeBankResponse();
			}else {
				validAccCount = tempValidCount+1;
			}
			if(validAccCount>2) {
				validAccCount =0;
			}
			logger.info("validAccCount::::::::"+validAccCount);
			//User Full-name double space replace into single space and & symbol into word
			String userFullName = request.getFullName();
			logger.info("userFullName::::::: "+userFullName);
			userFullName  = userFullName.replace("  ", " ");
			userFullName = userFullName.replace("&", "And");
			
			//cashfree Api 
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(bankverify_api)
			        .queryParam("name", "{name}")
			        .queryParam("bankAccount", "{bankAccount}")
			        .queryParam("ifsc", "{ifsc}")
//			        .queryParam("phone", "{phone}")
			        .encode()
			        .toUriString();
	
			Map<String, String> params = new HashMap<>();
			params.put("name", userFullName);
			params.put("bankAccount", request.getAccountNum());
			params.put("ifsc", request.getIfscCode());
//			params.put("phone", request.getPhoneNumber());

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			String token = commonService.getCashfreeAuthToken();
			logger.info(" commonservice.getCashfreeAuthToken()::::::"+ token);
			headers.add(HttpHeaders.AUTHORIZATION,"Bearer "+ token);
			logger.info("cashfree BankVerify request:::::"+urlTemplate);
			HttpEntity<CashfreeBankVerifyAPIrequest> entity = new HttpEntity<CashfreeBankVerifyAPIrequest>(headers);
			
			String response_str = restTemplate.exchange(urlTemplate, HttpMethod.GET, entity, String.class, params).getBody();
			logger.info("cashfree bank verify response_str::::::"+response_str);
			
			CashfreeBankverifyResponse response = new Gson().fromJson(response_str, CashfreeBankverifyResponse.class);
			logger.info("cashfree bank verify response::::::"+response);
			
			if (response != null) {
				if (response.getSubCode() == 200 && response.getAccountStatus().equals("VALID")) {
					logger.info("Bankverify Success --------------------------");
					if(validAccCount == 0) {
						Calendar calendar = Calendar.getInstance();
						calendar.add(Calendar.DAY_OF_WEEK, 7);
						Date endDate = calendar.getTime();
						logger.info("endDate::::::::: "+endDate);
						cashfreeBankResponse.setStartsAt(new Date());
						cashfreeBankResponse.setEndAt(endDate);
					}else{
						cashfreeBankResponse.setStartsAt(tempStartAt);
						cashfreeBankResponse.setEndAt(tempEndAt);								
					}
					cashfreeBankResponse.setCustomerId(request.getCid());
					cashfreeBankResponse.setValidCount(validAccCount);
					cashfreeBankResponse.setStatus(response.getStatus());
					cashfreeBankResponse.setSubCode(response.getSubCode());
					cashfreeBankResponse.setMessage(response.getMessage());
					cashfreeBankResponse.setAccountStatus(response.getAccountStatus());
					cashfreeBankResponse.setAccountStatusCode(response.getAccountStatusCode());
					
					cashfreeBankResponse.setNameAtBank(response.getData().getNameAtBank());
					cashfreeBankResponse.setRefId(response.getData().getRefId());
					cashfreeBankResponse.setBankName(response.getData().getBankName());
					cashfreeBankResponse.setUtr(response.getData().getUtr());
					cashfreeBankResponse.setCity(response.getData().getCity());
					cashfreeBankResponse.setBranch(response.getData().getBranch());
					cashfreeBankResponse.setMicr(response.getData().getMicr());
					cashfreeBankResponse.setNameMatchScore(response.getData().getNameMatchScore());
					cashfreeBankResponse.setNameMatchResult(response.getData().getNameMatchResult());
					logger.info("cashfreeBankResponse :::::::::::: "+cashfreeBankResponse);
					cashfreeBankRepository.save(cashfreeBankResponse);//save cash-free API response 
					logger.info("cashfree response saved in cashfreeBankResponse table");
					
					double nameMatchScore =Double.parseDouble(response.getData().getNameMatchScore());
					logger.info("nameMatchScore------------ "+nameMatchScore);
					if(nameMatchScore < 60) {
						//save in apiLogs to ensure the find out name mismatch customers
						String apiMsg = "name_match failed,bank verified name ="+response.getData().getNameAtBank()+" nameMatchScore = "+nameMatchScore;
						commonService.saveApiLogs("Pennydrop",cid, false,apiMsg);
						String msg =MonexoConstant.CASHFREE_NAME_MATCHFAILED.replace("{User}", userDetails.getFullName());
						return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
								msg);
					}
					
					BankDetailsSave banDetailsSave = bankSaveRepository.findByCustomerId(cid);
					logger.info("Bank Details before persist"+banDetailsSave);
					if (banDetailsSave == null) {
						banDetailsSave = new BankDetailsSave();
						b=true;//for fly-trigger 
					}
					banDetailsSave.setAccountNumber(accountNum);
					banDetailsSave.setCustomerId(cid);
					if (TextUtils.isEmpty(bankName)) {
						bankName = "none";
					}
					if (TextUtils.isEmpty(branchName)) {
						branchName = "none";
					}
					if (TextUtils.isEmpty(fullName)) {
						fullName = "none";
					}
					banDetailsSave.setBankName(response.getData().getBankName());
					banDetailsSave.setBranchName(response.getData().getBranch());
					banDetailsSave.setIfscCode(ifscCode);
					banDetailsSave.setAcountHolderName(response.getData().getNameAtBank());

					try {
						SalesForceStatusRespectToTable salesForceStatusRespectToTable = salesForceStatusRespectToTableRepository.getByCustomerIdAndTableName(cid, PaymentTableName.PENNY_DORP_BANKDETAILSSAVE.name());
						if(salesForceStatusRespectToTable == null) {
							salesForceStatusRespectToTable = new SalesForceStatusRespectToTable();
						}salesForceStatusRespectToTable.setCustomerId(cid);
						salesForceStatusRespectToTable.setPamymentTable(PaymentTableName.PENNY_DORP_BANKDETAILSSAVE.name());
						salesForceStatusRespectToTable.setPushMsg(OrderStatus.PENDING);
						salesForceStatusRespectToTable.setSalesforcePush(false);
						banDetailsSave.setSalesForceStatusRespectToTable(salesForceStatusRespectToTable);
						logger.info("SalesForceStatusRespectToTable saved  " + banDetailsSave);
					} catch (Exception e1) {
						logger.error("SalesForceStatusRespectToTable Failed to save  " + banDetailsSave);
					}
					
					bankSaveRepository.save(banDetailsSave);
					logger.info("DB saved BanDetailsSave ::::  " + banDetailsSave);

					if(userDetails.getScreenState().getId()<Constants.state_4) {
						ScreenState screenState = screenStateRepository.findByState(Constants.state_3);	
						userDetailRepository.updateState(cid, screenState.getState());
					}
					
					commonService.saveApiLogs("Pennydrop",cid, true,"pass");
					
					//salesForce api
					try {
						final BankDetailsSave persistPennyDropRequest = banDetailsSave;
						Runnable r = () -> {
							SalesForceResponsePacket sfResponse = salesforceService.pushPennyDrop(persistPennyDropRequest);
							if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
								salesForceStatusRespectToService.saveOrUpdate(cid, true, PaymentTableName.PENNY_DORP_BANKDETAILSSAVE.name());
							}
						};
						Thread t = new Thread(r);
						t.start();
					} catch (Exception e) {
						e.printStackTrace();
						logger.error("Error " + e.getMessage(), e);
					}
					
					//fly trigger for 1st time penny drop	
					if (b) {
						try {
							FlyyRequest flyyRequest = new FlyyRequest();
							flyyRequest.setExt_user_id(request.getCid());
							flyyRequest.setEvent_key("penny_drop");
							logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());

							flyyTriggerService.flyyTrigger(flyyRequest);

						} catch (Exception e) {
							logger.error("Error for Flyy event trigger " + e.getMessage(), e);

						}
					}
					//if no name returned in cash-free response
					if(response.getData().getNameAtBank().isEmpty()) {
						//screen state updated, user not allowed go further 
						ScreenState screenState = screenStateRepository.findByState(Constants.state_2);	
						userDetailRepository.updateState(cid, screenState.getState());
						commonService.saveApiLogs("Pennydrop",cid, false,"name_not_available");
						String msg =MonexoConstant.CASHFREE_NAME_UNAVAILABLE.replace("{User}", userDetails.getFullName());
						return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), msg);
					}
					return new ResponsePacket<Object>(response,
							MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
				}else {
					String[] status_Code = {"INSUFFICIENT_BALANCE","NPCI_UNAVAILABLE"};
					boolean isMatch =Arrays.asList(status_Code).contains(response.getAccountStatusCode());
					if(isMatch) {
						try {
							Map<String, Object> templateObject = new HashMap<>();
							logger.info("ex.getMessage---------------  "+response.getAccountStatusCode());
						 	String message = " Due to "+response.getAccountStatusCode()+", cashfree bank verification is down. The user will not be allowed to validate the account. Please connect with CASHFREE";
						 	templateObject.put("customerName", userDetails.getFullName());
						 	templateObject.put("message", message);
						 	String[] toArr = to.split(",");
							emailServiceImpl.sendServerDownMail(templateObject,toArr);
						 }catch (Exception e) {
								logger.error("Error while sending mail " + e.getMessage(), e);
						 }
			
						String errMsg = MonexoConstant.PENNYDROP_CONNECTION_FAIL;//no need of this msg as we try IDFC in this case
						if(status_Code[1].equals(response.getAccountStatusCode())) {
							errMsg = "There seems to be an NPCI downtime error. Please try again after sometime.";
							commonService.saveApiLogs("Pennydrop",cid, false,"paymentResponse.getErrorCode(): " + response.getMessage());
						}else {
							//try IDFC if insufficient balance in Casfree verification suite
							ResponsePacket<Object> PDresponse = pennyDropServiceImpl.validateMemberAccount(request);//change pennydrop response as per cashfree
							return PDresponse;
						}
						return new ResponsePacket<Object>(null,
								MonexoConstant.statusCode.get("204"), errMsg);
					}
					String msg ="Dear "+userDetails.getFullName()+", It seems to be "+response.getMessage()+" while validating your account. Please enter valid details and try again.";
					commonService.saveApiLogs("Pennydrop",cid, false,"paymentResponse.getErrorCode(): " + response.getMessage());
					return new ResponsePacket<Object>(response, MonexoConstant.statusCode.get("400"), msg);
				}
			}
			return new ResponsePacket<Object>(response, MonexoConstant.statusCode.get("204"),
				MonexoConstant.PENNYDROP_CONNECTION_FAIL);
		
		} catch (Exception ex) {
			logger.error("Error " + ex.getMessage(), ex);
			try {
				Map<String, Object> templateObject = new HashMap<>();
				
				UserDetails userDetails = userDetailRepository.findByCustomerId(request.getCid());
				logger.info("ex.getMessage---------------  "+ex.getMessage());
				if(ex.getMessage().contains("Source Unavailable")||ex.getMessage().contains("Gateway Timed Out") || ex.getMessage().contains("UNAVAILABLE") || ex.getMessage().contains("Insufficient Credits") || ex.getMessage().contains("Unauthorized Access")) {
				 	String message = "Cashfree bank verification is down due to "+ex.getMessage()+" . User will not be able to validate account. Please connect with CASHFREE";
				 	templateObject.put("customerName", userDetails.getFullName());
				 	templateObject.put("message", message);
				 	String[] toArr = to.split(",");
					emailServiceImpl.sendServerDownMail(templateObject,toArr);
				 }
			}catch (Exception e) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}
////			
////			String msg = MonexoConstant.FAILED;
////			if(ex.getMessage().contains("ResourceAccessException"))
//			String	msg = MonexoConstant.PENNYDROP_CONNECTION_FAIL;
//			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
//					msg);
			ResponsePacket<Object> PDresponse = pennyDropServiceImpl.validateMemberAccount(request);//change pennydrop response as per cashfree
			return PDresponse;
		}

	}
}