package com.monexo.marketplace.controller;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import javax.mail.MessagingException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.itextpdf.text.DocumentException;
import com.monexo.config.MonexoConstant;
import com.monexo.controller.BaseController;
import com.monexo.entity.BalanceTable;
import com.monexo.entity.Login;
import com.monexo.entity.ScreenState;
import com.monexo.entity.UserDetails;
import com.monexo.marketplace.request.MarketLoanCheckOutRequest;
import com.monexo.marketplace.request.RedimptionLoanUpdateRequest;
import com.monexo.marketplace.request.SecondaryMarketLoanCheckOutRequest;
import com.monexo.marketplace.response.Data;
import com.monexo.marketplace.response.FundTrasferResponse;
import com.monexo.marketplace.response.PrimaryMarketLoanDetailResponse;
import com.monexo.marketplace.response.PrimaryMarketLoansResponse;
import com.monexo.marketplace.response.RedimptionLoanAmountResponse;
import com.monexo.marketplace.response.SecondaryMarketResponse;
import com.monexo.repository.BalanceTableRepository;
import com.monexo.repository.FundsTransferRepository;
import com.monexo.repository.LoginRepository;
import com.monexo.repository.RedemptionConditionRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AppsFlyerUserRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.response.RedemptionLoanSubmitData;
import com.monexo.response.RedemptionLoanSubmitList;
import com.monexo.response.RedemptionResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.service.AppsFlyerService;
import com.monexo.serviceimpl.EmailServiceImpl;
import com.monexo.serviceimpl.PdfEditingService;
import com.monexo.serviceimpl.SchedularService;
import com.utility.Constants;

@RestController
public class SalesForceController extends BaseController {
	
	@Autowired
	private PdfEditingService pdfEditingService;
	
	@Autowired
	private LoginRepository loginRepository;
	
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private AppsFlyerService appsFlyerService;

	@Autowired
	private BalanceTableRepository balanceTableRepository;
	
	@Autowired
	private FundsTransferRepository fundsTransferRepository;
	
	@Autowired
	private RedemptionConditionRepository redemptionConditionRepository;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired
	private SchedularService schedularService;

	private static final Logger logger = LogManager.getLogger(SalesForceController.class);

	@SuppressWarnings("unchecked")
	@GetMapping(path = "/getAmountDetails")
	public ResponsePacket<Object> getAmountDetails(Authentication authentication,@RequestParam String customerId) {
		ResponsePacket response = new ResponsePacket();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			String apiName = getFundTrasferData + "/?customerId=" + customerId;
			logger.info("getAmountDetails::: API ="+apiName);
			HttpEntity<FundTrasferResponse> entity = new HttpEntity<FundTrasferResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));
			response = restTemplate.exchange(apiName, HttpMethod.GET, entity,
					ResponsePacket.class).getBody();

			logger.info("getAmountDetails response=== "+response);
			if (response != null) {
				ScreenState screenState = screenStateRepository.findByState(Constants.state_4);
				userDetailRepository.updateState(customerId, screenState.getState());
			}
		} catch (Exception e) {
			logger.error("getAmountDetails Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@SuppressWarnings("unchecked")
	@GetMapping(path = "/v2/getAmountDetails")
	public ResponsePacket<Object> getAmountDetailsV2(@RequestParam String customerId) {
		ResponsePacket<Object> response = new ResponsePacket();
		FundTrasferResponse fundTrasferResponse = new FundTrasferResponse();
		BalanceTable balanceTable = new BalanceTable();
		BalanceTable balanceData = new BalanceTable(); 
		double ift = 0;
		double balance = 0;
		int liveLoans = 0;
		Date ffd = null;
		Boolean marketMaker = false;
		try {
			String apiName = getFundTrasferData + "/?customerId=" + customerId;
			logger.info("v2-getAmountDetails::: API ={}",apiName);
			HttpEntity<FundTrasferResponse> entity = new HttpEntity<FundTrasferResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));
			fundTrasferResponse = restTemplate.exchange(apiName, HttpMethod.GET, entity,
					FundTrasferResponse.class).getBody();
			
			logger.info("fundTrasferResponse   "+fundTrasferResponse);
			if (fundTrasferResponse != null) {
				// to save invested amount and available balance in db 
				if(fundTrasferResponse.getData().getTotalFundsTransferred() != null) {
					logger.info("total amount transferred"+ fundTrasferResponse.getData().getTotalFundsTransferred().getTransactionAmount());
					logger.info("total available balance "+  fundTrasferResponse.getData().getTotalAvailableBalance().getAvailableBalance());
					
					ift = fundTrasferResponse.getData().getTotalFundsTransferred().getTransactionAmount();
					balance =  fundTrasferResponse.getData().getTotalAvailableBalance().getAvailableBalance();
					liveLoans = fundTrasferResponse.getData().getLiveLoans();
					ffd = fundTrasferResponse.getData().getFfd();
					marketMaker = fundTrasferResponse.getData().getMarketMaker();
					balanceData = balanceTableRepository.findByCustId(customerId,ift,balance,liveLoans,marketMaker);
					
					logger.info("balance data    "+balanceData);
				
					System.out.println("balance: "+balance+", ift: "+ift);
					if(balanceData == null || balanceData.getFirstFundDate() == null) {
						balanceTable.setAvailableBalance(balance);
						balanceTable.setTotalFundsTransferred(ift);
						balanceTable.setCustomer_id(customerId);
						balanceTable.setLiveLoans(liveLoans);
						balanceTable.setFirstFundDate(ffd);
						balanceTable.setMarketMaker(marketMaker);
						logger.info("balanceTable::::::"+balanceTable);
						balanceTableRepository.save(balanceTable);
					}
				}
				
				ScreenState screenState = screenStateRepository.findByState(Constants.state_4);
				userDetailRepository.updateState(customerId, screenState.getState());
				
				UserDetails userDetail = userDetailRepository.findByCustomerIdAndFirstTimeLogin(customerId);
				//on boardBy partner and user First time login send a mail T&C 
				if(userDetail != null) {
					
					userDetail.setFirstTimeLogin(false);
					userDetailRepository.save(userDetail);
					
					Login login = loginRepository.findByMobileNumber(userDetail.getPhoneNumber());
					
					String ip = login.getIp()!=null?login.getIp():""; 
					
					String userType = "I";
					
					/* Share Pdf to users */
					try {
						pdfEditingService.sharePdfToUser(userType,userDetail.getCustomerId(), userDetail.getFullName(), userDetail.getEmail(), userDetail.getPhoneNumber(), userDetail.getCreateDate().toString(), ip, userDetail.getCreateDate().toString(), userDetail.getPanDetails().getPan());
						logger.info("---------------PDF Shared Successfully-----------------");
					} catch (DocumentException | MessagingException | IOException e) {
						logger.info("Error :: {} LoginVerify---->sharePdfToUser Email Error :: {}", e.getMessage(),e);
					}
				}
			}
		} catch (Exception e) {
			logger.error("v2-getAmountDetails Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		
		response.setData(commonService.getBase64UIDemandForEnc(fundTrasferResponse.getData()));
		response.setMessage(fundTrasferResponse.getMessage());
		response.setStatusCode(fundTrasferResponse.getStatusCode());
		return response;
	}
	
	@SuppressWarnings("unchecked")
	@GetMapping(path = "/getSecondaryMarketList")
	public ResponsePacket<Object> getLoanList(Authentication authentication,@RequestParam String customerId, @RequestParam int pageNo,
			@RequestParam double minAmount, @RequestParam double maxAmount, @RequestParam int tenure,
			@RequestParam String loanGrade, @RequestParam String products) {
		ResponsePacket response = new ResponsePacket();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			HttpEntity<SecondaryMarketResponse> entity = new HttpEntity<SecondaryMarketResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			String apiName = getSecondaryMarketplace + "?customerId=" + customerId + "&pageNo=" + pageNo + "&minAmount="
					+ minAmount + "&maxAmount=" + maxAmount + "&tenure=" + tenure + "&loanGrade="
					+ loanGrade + "&products=" + products;
			logger.info("getSecondaryMarketList API=== "+apiName);

			response = restTemplate.exchange(apiName,HttpMethod.GET, entity, ResponsePacket.class).getBody();
			logger.info("getSecondaryMarketList response=== "+response);
		} catch (Exception e) {
			logger.error("getSecondaryMarketList Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;

	}

	@SuppressWarnings("unchecked")
	@GetMapping(path = "/v2/getSecondaryMarketList")
	public ResponsePacket<Object> V2getSecondaryMarketList(Authentication authentication,@RequestParam String customerId, @RequestParam int pageNo,
			@RequestParam double minAmount, @RequestParam double maxAmount, @RequestParam int tenure,
			@RequestParam String loanGrade, @RequestParam String products) {
		return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);

//		ResponsePacket response = new ResponsePacket();
//		try {
//			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
//			if(authObj instanceof  ResponsePacket) {
//				return (ResponsePacket<Object>)authObj;
//			}
//			customerId = (String)authObj;
//			HttpEntity<SecondaryMarketResponse> entity = new HttpEntity<SecondaryMarketResponse>(
//					headerComponent.getHttpHeader(commonService.getSalesfToken()));
//
//			String apiName = getSecondaryMarketplace + "?customerId=" + customerId + "&pageNo=" + pageNo + "&minAmount="
//					+ minAmount + "&maxAmount=" + maxAmount + "&tenure=" + tenure + "&loanGrade="
//					+ loanGrade + "&products=" + products;
//			logger.info("V2-getSecondaryMarketList API=== "+apiName);
//
//			response = restTemplate.exchange(apiName,HttpMethod.GET, entity, ResponsePacket.class).getBody();
//			logger.info("V2-getSecondaryMarketList response=== "+response);
//			response.setData(commonService.getBase64UIDemandForEnc(response.getData()));
//		} catch (Exception e) {
//			logger.error("V2-getSecondaryMarketList Error ::: " + e.getMessage(), e);
//			response.setMessage(e.getMessage());
//		}
//		return response;

	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getPrimaryMarketLoanDetail")
	public ResponsePacket<Object> getPrimaryMarketLoanDetail(Authentication authentication,@RequestParam String customerId,
			@RequestParam String contractId) {
		ResponsePacket response = new ResponsePacket();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			String apiName = primaryMarketLoanDetail + "/?customerId=" + customerId + "&contractId=" + contractId;
			logger.info("getPrimaryMarketLoanDetail API=== "+apiName);
			HttpEntity<PrimaryMarketLoanDetailResponse> entity = new HttpEntity<PrimaryMarketLoanDetailResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			response = restTemplate.exchange(apiName, HttpMethod.GET, entity, ResponsePacket.class)
					.getBody();

			logger.info("getPrimaryMarketLoanDetail response=== "+response);
		} catch (Exception e) {
			logger.error("getPrimaryMarketLoanDetail Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/saveMarketLoanCheckOut")
	public ResponsePacket<Object> saveMarketLoanCheckOut(Authentication authentication,
			@RequestBody List<MarketLoanCheckOutRequest> marketLoanCheckOutRequest) {

		ResponsePacket response = new ResponsePacket();
		try {
			
			Object authObj = commonService.getAuthCustomerIdOfmarketLoanCheckOutRequestList(authentication, marketLoanCheckOutRequest);
			if(authObj!=null) {
				return (ResponsePacket<Object>)authObj;
			}
			logger.info("saveMarketLoanCheckOut Request {}   URL = {}",marketLoanCheckOutRequest,marketLoanCheckOut);
			HttpEntity<List<MarketLoanCheckOutRequest>> entity = new HttpEntity<List<MarketLoanCheckOutRequest>>(
					marketLoanCheckOutRequest,
					headerComponent.getHttpHeader(commonService.getSalesfToken()));
			
			response = restTemplate
					.exchange(marketLoanCheckOut, HttpMethod.POST, entity, ResponsePacket.class).getBody();
			logger.info("saveMarketLoanCheckOut resoponse=== {}",response);
			
			Double sum = marketLoanCheckOutRequest.stream().
					filter(s-> s.getYourFunding()!= null ).
					mapToDouble(s-> Double.parseDouble(s.getYourFunding())).
					sum();
		
			logger.info("response.getStatusCode():{}",response.getStatusCode());
			
			if(response.getStatusCode().equals("200")){
				
				String os = userDetailRepository.findByCustomerId(marketLoanCheckOutRequest.get(0).getCustomerId()).getOsType();
				
				AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
				logger.info("Appsfly PrimaryMarket Request entered: ");
				appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
				appsFlyRequest.setCustomerId(marketLoanCheckOutRequest.get(0).getCustomerId());
				appsFlyRequest.setEvent(MonexoConstant.AF_MANUALFUNDING);
				appsFlyRequest.setRevenue(String.valueOf(sum));
				logger.info("Appsfly PrimaryMarket exited: ");
				appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
				logger.info("Appsfly PrimaryMarket Request: {}",appsFlyRequest);
				
				if(marketLoanCheckOutRequest != null) {
		        	for(int i=0; i<marketLoanCheckOutRequest.size(); i++) { 
		        			try {   
	        						FlyyRequest flyyRequest = new FlyyRequest();
			        				logger.info("Flyy {} Request entered: ",MonexoConstant.INVEST_LOAN);
			        				flyyRequest.setExt_user_id(marketLoanCheckOutRequest.get(0).getCustomerId());
			        				flyyRequest.setEvent_key(MonexoConstant.INVEST_LOAN);
			        				flyyRequest.setEvent_data(" { \"amount\" : "+ Double.parseDouble((marketLoanCheckOutRequest.get(i).getYourFunding())) + "}");
			        				logger.info("Flyy {} exited: ", MonexoConstant.INVEST_LOAN);
			        				logger.info("Event Trigger for Flyy data: {}", flyyRequest);
			        				flyyTriggerService.flyyTrigger(flyyRequest);
				        		} catch (Exception e) {
		    					logger.error("Error :: {} for Flyy event trigger {}", e.getMessage() ,e);
		        			}  
		        	}
		        }
				
			}
		
		} catch (Exception e) {
			logger.error("Error :: {} saveMarketLoanCheckOut Error {} ::: ", e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@SuppressWarnings("unchecked")
	@GetMapping(path = "/getRedimptionLoanAmount")
	public ResponsePacket<Object> getRedimptionLoanAmount(Authentication authentication,@RequestParam String customerId) {
		ResponsePacket response = new ResponsePacket();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			String apiName = redimptionLoanAmountUrl + "/?customerId=" + customerId;
			logger.info("getRedimptionLoanAmount API=== "+apiName);
			HttpEntity<RedimptionLoanAmountResponse> entity = new HttpEntity<RedimptionLoanAmountResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			response = restTemplate.exchange(apiName, HttpMethod.GET,
					entity, ResponsePacket.class).getBody();
			logger.info("getRedimptionLoanAmount response=== "+response);
			return response;
		} catch (Exception e) {
			logger.error("getRedimptionLoanAmount Error ::: " + e.getMessage(), e);

		}
		return response;
	}
	
	@SuppressWarnings("unchecked")
	@GetMapping(path = "/v2/getRedemptionLoanAmount")
	public ResponsePacket<Object> getRedemptionLoanAmount(Authentication authentication,@RequestParam String customerId) {
		return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
//		ResponsePacket response = new ResponsePacket();
//		try {
//			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
//			if(authObj instanceof  ResponsePacket) {
//				return (ResponsePacket<Object>)authObj;
//			}
//			customerId = (String)authObj;
//			Date currentdate;
//			long investorVintage= 0;
////			double totalInvestedAmount = 0;
////			totalInvestedAmount = balanceTableRepository.getTFT(customerId);
//			BalanceTable data = balanceTableRepository.getById(customerId);         //get customer A/C data
//			logger.info("BalanceTable "+data);
//			Date firstFundDate = data.getFirstFundDate();
//			Boolean marketMaker = data.getMarketMaker();
//			logger.info("firstFundDate "+firstFundDate);
//			if(firstFundDate == null || data.getLiveLoans() == 0) {
//				RedemptionResponse redemptionResponse = new RedemptionResponse();
//				redemptionResponse.setIsSfRes(false);
//				redemptionResponse.setRedemptionMsg(MonexoConstant.REDEMPTION_ERROR);
//				return new ResponsePacket<Object>(redemptionResponse,  MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS); 
//			}
//			
//			if(firstFundDate != null && data.getLiveLoans() != 0) {         //allow only transfered fund and had live loan 
//				//to calculate investor Vintage
//				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//				String tdyStr =sdf.format(new Date());
//				currentdate = sdf.parse(tdyStr);
//				long timeDiffMillis = currentdate.getTime() - firstFundDate.getTime();
//				investorVintage = TimeUnit.DAYS.convert(timeDiffMillis, TimeUnit.MILLISECONDS);
//				// get redemptionDay by total fund transfer
//				long redemptionDay = redemptionConditionRepository.getRedemptionDays(data.getTotalFundsTransferred());  
//			
//				if((investorVintage >= redemptionDay) || marketMaker) {
//					String apiName = redimptionLoanAmountUrl + "/?customerId=" + customerId;
//					logger.info("getRedimptionLoanAmount API=== "+apiName);
//					HttpEntity<RedimptionLoanAmountResponse> entity = new HttpEntity<RedimptionLoanAmountResponse>(
//							headerComponent.getHttpHeader(commonService.getSalesfToken()));
//	
//					response = restTemplate.exchange(apiName, HttpMethod.GET,
//							entity, ResponsePacket.class).getBody();
//					logger.info("getRedemptionLoanAmount response=== "+response);
//					return response;
//				}
//				//redemption days and redemption date response
//				int daysToRedemption = (int)(redemptionDay - investorVintage);
//				SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
//				Calendar calendar = Calendar.getInstance();
//				calendar.add(Calendar.DAY_OF_MONTH, daysToRedemption);
//				String redemptionDate = format1.format(calendar.getTime());
//				RedemptionResponse redemptionResponse = new RedemptionResponse();
//				redemptionResponse.setDaysToRedemption(daysToRedemption);
//				redemptionResponse.setRedemtionDate(redemptionDate);
//				redemptionResponse.setIsSfRes(false);
//				System.out.println("redemptionDay "+redemptionDay+"- investorVintage"+investorVintage+" = "+redemptionResponse);
//				return new ResponsePacket<Object>(redemptionResponse,  MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
//			}else {
//				return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("200"), MonexoConstant.REDEMPTION_ERROR);
//			}
//		} catch (Exception e) {
//			logger.error("getRedemptionLoanAmount Error ::: " + e.getMessage(), e);
//			return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
//		}
//		return response;
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/secondaryMarketLoanCheckOut")
	public ResponsePacket<Object> getsecondaryMarketLoanCheckOut(Authentication authentication,
			@RequestBody List<SecondaryMarketLoanCheckOutRequest> SecondaryMarketLoanCheckOutRequest) {
		ResponsePacket loanResponse = new ResponsePacket();
		try {
			Object authObj = commonService.getAuthCustomerIdOfSecondaryMarketLoanCheckOutList(authentication, SecondaryMarketLoanCheckOutRequest);
			if(authObj!=null) {
				return (ResponsePacket<Object>)authObj;
			}
			logger.info("secondaryMarketLoanCheckOut AIP=== "+SecondaryMarketLoanCheckOutRequest);
			HttpEntity<List<SecondaryMarketLoanCheckOutRequest>> entity = new HttpEntity<List<SecondaryMarketLoanCheckOutRequest>>(
					SecondaryMarketLoanCheckOutRequest, 
					headerComponent.getHttpHeader(commonService.getSalesfToken()));
			loanResponse = restTemplate
					.exchange(secondaryMarketLoan, HttpMethod.POST, entity, ResponsePacket.class)
					.getBody();
			logger.info("secondaryMarketLoanCheckOut response=== "+loanResponse);
			
		} catch (Exception e) {
			logger.error("secondaryMarketLoanCheckOut Error ::: " + e.getMessage(), e);
			loanResponse.setMessage(e.getMessage());
		}
		return loanResponse;
	}

	@GetMapping("/getInvesmentDetails")
	public ResponsePacket<Object> getInvesmentDetails(Authentication authentication,
			@RequestParam String investmentOrderId) {
		ResponsePacket detailsResponse = new ResponsePacket();
		try {

			String apiName  = RestSecondaryMarketPlaceDetails + "/?investmentOrderId=" + investmentOrderId;
			logger.info("getInvesmentDetails AIP=== "+apiName);
			HttpEntity<FundTrasferResponse> entity = new HttpEntity<FundTrasferResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			detailsResponse = restTemplate
					.exchange(apiName,HttpMethod.GET, entity, ResponsePacket.class)
					.getBody();

			logger.info("getInvesmentDetails AIP=== "+detailsResponse);
		} catch (Exception e) {
			logger.error("getInvesmentDetails Error ::: " + e.getMessage(), e);
			detailsResponse.setMessage(e.getMessage());
		}
		return detailsResponse;
	}
	@SuppressWarnings("unchecked")
	@GetMapping(path = "/v2/getprimeryMarketLoans")
	public ResponsePacket<Object> V2getprimeryMarketLoans(Authentication authentication,@RequestParam String customerId, @RequestParam int pageNo,
			@RequestParam double minAmount, @RequestParam double maxAmount, @RequestParam int tenure,
			@RequestParam String loanGrade, @RequestParam String products) {
		ResponsePacket response = new ResponsePacket();

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			String apiName = getPrimaryMarketData + "?customerId=" + customerId + "&pageNo=" + pageNo + "&minAmount="
					+ minAmount + "&maxAmount=" + maxAmount + "&tenure=" + tenure + "&loanGrade="
					+ loanGrade + "&products=" + products;
					logger.info("getprimeryMarketLoans AIP=== "+apiName);
			HttpEntity<PrimaryMarketLoansResponse> entity = new HttpEntity<PrimaryMarketLoansResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			response = restTemplate.exchange(apiName, HttpMethod.GET, entity, ResponsePacket.class)
					.getBody();
			logger.info("V2 getprimeryMarketLoans AIP=== "+response);
			response.setData(commonService.getBase64UIDemandForEnc(response.getData()));
		} catch (Exception e) {
			logger.error("V2 getprimeryMarketLoans Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;

	}
	@SuppressWarnings("unchecked")
	@GetMapping(path = "/getprimeryMarketLoans")
	public ResponsePacket<Object> LoanList(Authentication authentication,@RequestParam String customerId, @RequestParam int pageNo,
			@RequestParam double minAmount, @RequestParam double maxAmount, @RequestParam int tenure,
			@RequestParam String loanGrade, @RequestParam String products) {
		ResponsePacket response = new ResponsePacket();

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			String apiName = getPrimaryMarketData + "?customerId=" + customerId + "&pageNo=" + pageNo + "&minAmount="
					+ minAmount + "&maxAmount=" + maxAmount + "&tenure=" + tenure + "&loanGrade="
					+ loanGrade + "&products=" + products;
					logger.info("getprimeryMarketLoans AIP=== "+apiName);
			HttpEntity<PrimaryMarketLoansResponse> entity = new HttpEntity<PrimaryMarketLoansResponse>(
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			response = restTemplate.exchange(apiName, HttpMethod.GET, entity, ResponsePacket.class)
					.getBody();
			logger.info("getprimeryMarketLoans AIP=== "+response);
		} catch (Exception e) {
			logger.error("getprimeryMarketLoans Error ::: " + e.getMessage(), e);
			response.setMessage(e.getMessage());
		}
		return response;

	}

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/getRedimptionLoanUpdated")
	public ResponsePacket<Object> getRedimptionLoanUpdated(Authentication authentication,@RequestBody List<RedimptionLoanUpdateRequest> redimptionLoanUpdateRequest) {
		ResponsePacket response = new ResponsePacket();
		Gson gson=new Gson();
		try {
			
			Object authObj = commonService.getAuthCustomerIdOfRedimptionList(authentication, redimptionLoanUpdateRequest);
			if(authObj!=null) {
				return (ResponsePacket<Object>)authObj;
			}
			logger.info("getRedimptionLoanUpdated AIP=== "+redimptionLoanUpdateRequest);
			HttpEntity<List<RedimptionLoanUpdateRequest>> entity = new HttpEntity<List<RedimptionLoanUpdateRequest>>(
					redimptionLoanUpdateRequest,
					headerComponent.getHttpHeader(commonService.getSalesfToken()));

			response = restTemplate
					.exchange(redimptionLoanUpdate, HttpMethod.POST, entity, ResponsePacket.class).getBody();
			logger.info("getRedimptionLoanUpdated Response=== "+response);
			if(response.getStatusCode().equals("200")) {
				RedemptionLoanSubmitData redemptionLoanSubmitData=gson.fromJson(gson.toJson(response.getData()), RedemptionLoanSubmitData.class) ;
				
				logger.info("redemptionLoanSubmitData::::::"+redemptionLoanSubmitData);
				List<RedemptionLoanSubmitList> rlsr = redemptionLoanSubmitData.getLoanList();
				logger.info("rlsr::::::"+rlsr);
				UserDetails ud = userDetailRepository.findByCustomerId(redimptionLoanUpdateRequest.get(0).getCustomerId());
				Map<String, Object> templateObject = new HashMap<String, Object>();
				templateObject.put("listdata", rlsr);
				templateObject.put("name", ud.getFullName());
				
				emailServiceImpl.sendRedemptionListMail(templateObject, MonexoConstant.REDEMPTION_LIST_SUBJECT, ud.getEmail());
			}
			
			return response;
		} catch (Exception e) {
			logger.error("getRedimptionLoanUpdated Error ::: " + e.getMessage(), e);
//			response.setMessage(e.getMessage());
		}
		return response;
	}
	
//	@PostMapping("/mailtest")
//	public void redemptionLoanSubmitMail(@RequestParam String url) {
//		Gson gson=new Gson();
//		
//		ResponsePacket response = new ResponsePacket();
//		 HttpHeaders headers = new HttpHeaders();
//		 headers.setContentType(MediaType.TEXT_PLAIN);
//		 HttpEntity entity = new HttpEntity(headers);
//		response = restTemplate
//				.exchange(url, HttpMethod.GET, entity, ResponsePacket.class).getBody();
//		logger.info("response::::::"+response);
//		if(response.getStatusCode().equals("200")) {
//			RedemptionLoanSubmitData redemptionLoanSubmitData=gson.fromJson(gson.toJson(response.getData()), RedemptionLoanSubmitData.class) ;
//			
//			logger.info("redemptionLoanSubmitData::::::"+redemptionLoanSubmitData);
//			List<RedemptionLoanSubmitList> rlsr = redemptionLoanSubmitData.getLoanList();
//			logger.info("rlsr::::::"+rlsr);
//			UserDetails ud = userDetailRepository.findByCustomerId("CID-000834047");//rlsr.get(0).getCustomerId()
//			Map<String, Object> templateObject = new HashMap<String, Object>();
//			templateObject.put("listdata", rlsr);
//			templateObject.put("name", ud.getFullName());
//		
//			try {
//				emailServiceImpl.sendRedemptionListMail(templateObject, MonexoConstant.REDEMPTION_LIST_SUBJECT, ud.getEmail());
//			} catch (MessagingException ex) {
//				logger.error("Error while sending mail " + ex.getMessage(), ex);
//			}
//		}else {
//			System.out.println("status 400::::");
//		}
//		
//	}
	
	@PostMapping("/sipStausMail")
	public void sipStausMail(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date createDate) {
		logger.info("sip status:::::::");
		try {
			schedularService.sipStausMail(createDate);  //created Date added in the params
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.info("error on sipStausMail ::::::"+e.getMessage(),e);
		}
	}
}