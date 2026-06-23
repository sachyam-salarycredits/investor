package com.monexo.serviceimpl;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.Period;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.enm.OrderStatus;
import com.monexo.enm.PaymentTableName;
import com.monexo.entity.ApiLogs;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.entity.ScreenState;
import com.monexo.entity.UserDetails;
import com.monexo.entity.pennydrop.PennyDropAPIResponse;
import com.monexo.entity.pennydrop.PennyDropPaymentResponse;
import com.monexo.entity.pennydrop.PennydropPaymentTransactionResponse;
import com.monexo.entity.pennydrop.PennydropResponseMessageBody;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.PennyDropRepository;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;
import com.monexo.repository.ScreenStateRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.FlyyRequest;
import com.monexo.request.PennyDropAPIRequest;
import com.monexo.request.PennyDropRequest;
import com.monexo.request.PennydropMessageBody;
import com.monexo.request.PennydropMessageHeader;
import com.monexo.request.PennydropPaymentRequest;
import com.monexo.request.PennydropPaymentTransactionRequest;
import com.monexo.response.CashfreeBankverifyResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.SalesforceService;
import com.utility.Constants;

@Service
public class PennyDropServiceImpl {
	private static final Logger logger = LogManager.getLogger(PennyDropServiceImpl.class);

	@Autowired
	private UserDetailRepository userDetailsRepository;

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
	
	@Value("${penny-drop.key}")
	private String key;
	@Value("${penny-drop.client-code}")
	private String clientCode;
	
	@Value("${serverDown.mail.to}")
	private String to;
	

	public static String hmacWithJava(String algorithm, String data, String key)
			throws NoSuchAlgorithmException, InvalidKeyException {
		SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), algorithm);
		Mac mac = Mac.getInstance(algorithm);
		mac.init(secretKeySpec);
		return bytesToHex(mac.doFinal(data.getBytes()));
	}

	@Autowired
	MonexoCerService monexoCerService;

	public static String bytesToHex(byte[] hash) {
		StringBuilder hexString = new StringBuilder(2 * hash.length);
		for (byte h : hash) {
			String hex = Integer.toHexString(0xff & h);
			if (hex.length() == 1)
				hexString.append('0');
			hexString.append(hex);
		}
		return hexString.toString();
	}

	public String getTxnid() {
		Date dNow = new Date();
		SimpleDateFormat ft = new SimpleDateFormat("yyMMddhhmmssMs");
		String datetime = ft.format(dNow);
		datetime = datetime.substring(0, datetime.length() - 2);

		System.out.println(datetime);
		logger.info("Datetime :::: " + datetime);

		return datetime;
	}

//	@PostConstruct
	public ResponsePacket<Object> validateMemberAccount(PennyDropRequest request) {

		PennyDropAPIResponse pennyDropAPIResponse = null;
		int validAccCount = 0;
		Date tempStartAt = null;
		Date tempEndAt = null;
		try {
//			PennyDropRequest request = new PennyDropRequest();
//			request.setAccountNum("20011101015011");
//			request.setIfscCode("SIMB0002233");
			
			boolean b = false;

			String accountNum = request.getAccountNum();
			String bankName = request.getBankName();
			String branchName = request.getBranchName();
			String cid = request.getCid();
			String fullName = request.getFullName().replace("  ", " ");
			String ifscCode = request.getIfscCode();

			UserDetails userDetails = this.userDetailsRepository.findByCustomerId(cid);
			logger.info("UserDetails :::: " + userDetails);

			if (userDetails == null) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.INVALID_CUSTOMER_ID);
			}
			

			PennyDropAPIResponse pennyDropValidAcc = pennyDropRepository.findByCustomerId(cid);
			Integer tempValidCount = null;
			if(null!=pennyDropValidAcc) {
				tempValidCount = pennyDropValidAcc.getPaymentTransactionResp().getMsgBdy().getPaymentRes().getValidCount();
				PennyDropPaymentResponse pennyDropPaymentResponseValidAcc =  pennyDropValidAcc.getPaymentTransactionResp().getMsgBdy().getPaymentRes();
			    tempStartAt = pennyDropPaymentResponseValidAcc.getStasrtAt();
				tempEndAt = pennyDropPaymentResponseValidAcc.getEndAt();
			}
			if(tempValidCount !=null && pennyDropValidAcc!=null && tempValidCount == 2){
				PennyDropPaymentResponse pennyDropPaymentResponseValidAcc =  pennyDropValidAcc.getPaymentTransactionResp().getMsgBdy().getPaymentRes();
				tempStartAt= pennyDropPaymentResponseValidAcc.getStasrtAt();
				tempEndAt = pennyDropPaymentResponseValidAcc.getEndAt();
			    Period age = Period.between(commonService.convertToLocalDate(tempStartAt), commonService.convertToLocalDate(tempEndAt));
			    if(age.getDays()<=7) {
			    	return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
							"You can`t validate your account more then two times.");	
			    }
			}
			if(tempValidCount == null) {
				validAccCount = 1;
			}else {
				validAccCount = tempValidCount+1;
			}
			if(validAccCount>2) {
				validAccCount =1;
			}
			
			PennyDropAPIRequest apiRequest = new PennyDropAPIRequest();
			PennydropPaymentTransactionRequest txnRqst = new PennydropPaymentTransactionRequest();
			PennydropMessageHeader msgHdr = new PennydropMessageHeader();
			PennydropMessageBody msgBdy = new PennydropMessageBody();
			PennydropPaymentRequest paymentReq = new PennydropPaymentRequest();
			String txnid = getTxnid();

			// msgHdr
			msgHdr.setMsgId(txnid);
			msgHdr.setCnvId(txnid);
			msgHdr.setExtRefId(txnid);
			msgHdr.setBizObjId("");
			msgHdr.setAppId("LULUUAT");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
			String format = sdf.format(new Date());
			msgHdr.setTimestamp(format);
			
			//User Fullname duble space replace into sigle space and & symbol into word
			String userFullName = userDetails.getFullName();
			userFullName  = userFullName.replace("  ", " ");
			userFullName = userFullName.replace("&", "And");

			// paymentReq
			paymentReq.setBeneAccNo(accountNum);
			paymentReq.setBeneAccType("SA");
			paymentReq.setBeneAddr1("test");
			paymentReq.setBeneAddr2("");
			paymentReq.setBeneMail(userDetails.getEmail());
			paymentReq.setBeneMobile("91"+userDetails.getPhoneNumber());
			paymentReq.setBeneName(userFullName);
			paymentReq.setClientCode(clientCode);
			paymentReq.setCustTxnRef(txnid);
			paymentReq.setIfsc(ifscCode);
			paymentReq.setPaymentType("IMPS");
			paymentReq.setPurposeCode("DISBURSEMENT");
			paymentReq.setRemarks("6th|TEST|TRANT");
			paymentReq.setRemitInfo1("");
			paymentReq.setRemitInfo2("");
			paymentReq.setTranAmount("1");
			paymentReq.setTranCcy("INR");
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			String format1 = sdf1.format(new Date());
			String replaceAll = format1.replaceAll("-", "");
			paymentReq.setValueDate(replaceAll);

			// msgBdy
			msgBdy.setPaymentReq(paymentReq);

			// txnRqst
			txnRqst.setMsgHdr(msgHdr);
			txnRqst.setMsgBdy(msgBdy);

			// apiRequest
			apiRequest.setPaymentTransactionReq(txnRqst);

			SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String format3 = sdf3.format(new Date());
			String string = new Gson().toJson(apiRequest);
			String data = format3 + string;
			String hmacWithJava = null;
			hmacWithJava = PennyDropServiceImpl.hmacWithJava("HmacSHA256", data, key);

			logger.info("Pennydrop request Packet : : : {}", new Gson().toJson(apiRequest));
			pennyDropAPIResponse = monexoCerService.validateAccount(hmacWithJava, format3,
					apiRequest);

			logger.info("Pennydrop Response :::: {}",pennyDropAPIResponse);
			
			if (pennyDropAPIResponse != null) {
				PennydropPaymentTransactionResponse paymentTransactionResp = pennyDropAPIResponse
						.getPaymentTransactionResp();
				if (paymentTransactionResp != null) {
					PennydropResponseMessageBody msgBody = paymentTransactionResp.getMsgBdy();
					if (msgBody != null) {
						PennyDropPaymentResponse payemntResponse = msgBody.getPaymentRes();
//						if (payemntResponse.getStatus().equalsIgnoreCase("S")&& payemntResponse.getStatusDesc().equalsIgnoreCase("Success")) {
							if (payemntResponse.getStatus().equalsIgnoreCase("S")&& payemntResponse.getErrorCode().equalsIgnoreCase("PAY000")) {
							logger.info("PennyDrop Success --------------------------");
							pennyDropAPIResponse.setCustomerRecordId(cid);
							paymentTransactionResp.setCustomerRecordId(cid);
							msgBody.setCustomerRecordId(cid);
							payemntResponse.setCustomerRecordId(cid);
							if(validAccCount == 1 ) {
								Calendar calendar = Calendar.getInstance();
								calendar.add(Calendar.DAY_OF_WEEK, 1);
								Date endDate = calendar.getTime();
								pennyDropAPIResponse.getPaymentTransactionResp().getMsgBdy().getPaymentRes().setStasrtAt(new Date());
								pennyDropAPIResponse.getPaymentTransactionResp().getMsgBdy().getPaymentRes().setEndAt(endDate);
							}else if(validAccCount == 2) {
								pennyDropAPIResponse.getPaymentTransactionResp().getMsgBdy().getPaymentRes().setStasrtAt(tempStartAt);
								pennyDropAPIResponse.getPaymentTransactionResp().getMsgBdy().getPaymentRes().setEndAt(tempEndAt);								
							}
							pennyDropAPIResponse.getPaymentTransactionResp().getMsgBdy().getPaymentRes().setValidCount(validAccCount);
							pennyDropRepository.save(pennyDropAPIResponse);
							BankDetailsSave banDetailsSave = bankSaveRepository.findByCustomerId(cid);
							logger.info("Bank Details before persist"+banDetailsSave);
							if (banDetailsSave == null) {
								banDetailsSave = new BankDetailsSave();
								b=true;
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

							banDetailsSave.setBankName(bankName);
							banDetailsSave.setBranchName(branchName);
							banDetailsSave.setIfscCode(ifscCode);
							banDetailsSave.setAcountHolderName(fullName);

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
								userDetailsRepository.updateState(cid, screenState.getState());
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
						}else {
							
							commonService.saveApiLogs("Pennydrop",cid, false,"payemntResponse.getErrorCode(): " + payemntResponse.getErrorCode());
							return new ResponsePacket<Object>(null,
									MonexoConstant.statusCode.get("400"), MonexoConstant.PENNYDROP_CONNECTION_FAIL);//CFres:::changed to 400 response
						}
					}else {
						commonService.saveApiLogs("Pennydrop",cid, false,"PennydropResponseMessageBody is null ");
					}
					
					
					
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
					
					CashfreeBankverifyResponse cfRes = new CashfreeBankverifyResponse();
					cfRes.setAccountStatusCode("ACCOUNT_IS_VALID");
					cfRes.setMessage("Bank Account details verified successfully");
					return new ResponsePacket<Object>(cfRes,
							MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS); //CFres::change to 200

				}
			}

			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.PENNYDROP_CONNECTION_FAIL);//CFres::changed to 204  
		} catch (Exception ex) {
			
			logger.error("Error " + ex.getMessage(), ex);
			
			try {
				Map<String, Object> templateObject = new HashMap<>();
				
				UserDetails userDetails = this.userDetailsRepository.findByCustomerId(request.getCid());
				
				if(ex.getMessage().contains("Source Unavailable")||ex.getMessage().contains("Gateway Timed Out") || ex.getMessage().contains("UNAVAILABLE") || ex.getMessage().contains("Insufficient Credits") || ex.getMessage().contains("Unauthorized Access")) {
					
					String message = "Pennydrop is down . User will not be able to validate account. Please connect with IDFC bank";
					templateObject.put("customerName", userDetails.getFullName());
					templateObject.put("message", message);
					String[] toArr = to.split(",");
					emailServiceImpl.sendServerDownMail(templateObject,toArr);
					
				}
			}
			
			catch (Exception e) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}
			
			String msg = MonexoConstant.PENNYDROP_CONNECTION_FAIL;
			if(ex.getMessage().contains("ResourceAccessException"))
				msg = MonexoConstant.PENNYDROP_CONNECTION_FAIL;
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),//CFres:::change to 204
					msg);
		}

	}

}
