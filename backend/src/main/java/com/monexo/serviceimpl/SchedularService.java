package com.monexo.serviceimpl;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.transaction.Transactional;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.dto.MultipleSIPMailDTO;
import com.monexo.dto.NachResponseMailDTO;
import com.monexo.enm.OrderStatus;
import com.monexo.enm.PaymentTableName;
import com.monexo.entity.ApiLogs;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.CashfreeBankResponse;
import com.monexo.entity.FundsTransfer;
import com.monexo.entity.HistoryQuizData;
import com.monexo.entity.HistoryQuizResponseEntity;
import com.monexo.entity.HistorySurveyData;
import com.monexo.entity.HistorySurveyResponseEntity;
import com.monexo.entity.MultipleSip;
import com.monexo.entity.OrderDetails;
import com.monexo.entity.PanDetails;
import com.monexo.entity.QuizData;
import com.monexo.entity.QuizResponseEntity;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.entity.SipToggle;
import com.monexo.entity.SurveyData;
import com.monexo.entity.SurveyResponseEntity;
import com.monexo.entity.UpiStorageMandateData;
import com.monexo.entity.UserDetails;
import com.monexo.entity.sip.Sip;
import com.monexo.repository.ApiLogsRepository;
import com.monexo.repository.AppVersionRepository;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.CashfreeBankResponseRepository;
import com.monexo.repository.FundsTransferRepository;
import com.monexo.repository.HistoryQuizRepository;
import com.monexo.repository.HistoryQuizResponseRepository;
import com.monexo.repository.HistorySurveyRepository;
import com.monexo.repository.HistorySurveyRespRepository;
import com.monexo.repository.MultipleSipRepo;
import com.monexo.repository.OrderDetailsRepository;
import com.monexo.repository.PanRepository;
import com.monexo.repository.QuizDataRepository;
import com.monexo.repository.QuizResponseRepository;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;
import com.monexo.repository.SipNachRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.SipToggleRepository;
import com.monexo.repository.SurveyDataRepository;
import com.monexo.repository.SurveyResponseRepository;
import com.monexo.repository.UpiStorageMandateDataRepo;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AppsFlyerUserRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.service.AppsFlyerService;
import com.monexo.service.FlyyTriggerService;
import com.utility.Constants;

@Service
public class SchedularService {

	private static final Logger logger = LogManager.getLogger(SchedularService.class);
	@Autowired
	private SalesForceStatusRespectToTableRepository salesForceStatusRespectToTableRepository;

	@Autowired
	private SalesforceServiceImpl salesforceServiceImpl;

	@Autowired
	private SipRepository sipRepository;

	@Autowired
	private FundsTransferRepository fundsTransferRepository;

	@Autowired
	private BankDetailsSaveRepository bankDetailsSaveRepository;
	
	@Autowired
	private QuizDataRepository quizDataRepository;
	
	@Autowired
	private QuizResponseRepository quizResponseRepository;
	
	@Autowired
	private HistoryQuizRepository historyQuizRepository;
	
	@Autowired
	private HistoryQuizResponseRepository historyquizResponseRepository;
	
	@Autowired
	private SurveyDataRepository surveyDataRepository;
	
	@Autowired
	private SurveyResponseRepository surveyResponseRepository;
	
	@Autowired
	private HistorySurveyRepository historySurveyRepository;
	
	@Autowired
	private HistorySurveyRespRepository historySurveyRespRepository;
	
	@Autowired
	private ApiLogsRepository apiLogsRepository; 
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	private AppsFlyerService appsFlyerService;
	
	@Autowired
	private FlyyTriggerService flyyTriggerService;
	
	@Autowired
	private OrderDetailsRepository orderDetailsRepository;

	@Autowired
	private UpiStorageMandateDataRepo upiStorageMandateDataRepo;

	@Autowired
	private SipToggleRepository sipToggleRepository;

	@Autowired
	private SipServiceImpl sipServiceImpl;
	
	@Autowired
	private PanRepository panRepository;
	
	@Autowired
	private MultipleSipRepo multipleSipRepo;
	
	@Autowired
	private SipNachRepository sipNachRepository;
	
	@Autowired
    private AppVersionRepository appVersino;
	
	@Autowired
	private CashfreeBankResponseRepository cashfreeBankRepository;
	
	@Value("${spring.profiles.active}")
	private String profile; 
	
	@Value("${t-c.sip-rep-path}")
	private String sipRepPath;
	
	public void cashFreeFundTransferSchedular() {

		logger.info("Started cashFreeFundTransferSchedular:::::::::::::::::::::");
		List<SalesForceStatusRespectToTable> pendingList = salesForceStatusRespectToTableRepository
				.getListBySalesforcePushByPaymentTable(false,PaymentTableName.CASHFREE_FUNDTRANSFER.name());

		logger.info("Payment CashFreeFundTransfer due Size:::::::::::::::::::::::::::::::{}",pendingList.size());
		for (SalesForceStatusRespectToTable entiy : pendingList) {
			Runnable r = () -> {
			if (entiy.getPamymentTable().equals(PaymentTableName.CASHFREE_FUNDTRANSFER.name())) {
				logger.info("Payment Entiy ID:::::::::::::::::::::::::::::::{}",entiy.getId());
				FundsTransfer fundTransfer = fundsTransferRepository
						.findFundsTransferByCustomerId(entiy.getCustomerId());
				SalesForceResponsePacket sfResponse = salesforceServiceImpl.pushFunds(fundTransfer);
				if (fundTransfer.getOrderStatus().name().equals(OrderStatus.SUCCESS.name()) && (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) ) {
					entiy.setPushMsg(OrderStatus.SUCCESS);
					entiy.setSalesforcePush(true);
					fundTransfer.setSalesForceStatusRespectToTable(entiy);
					fundsTransferRepository.save(fundTransfer);
					logger.info("FundsTransfer salesforce done with dib :: {}",entiy);
					
				}else {
					logger.info("FundsTransfer salesforce failed with dib :: {}",entiy);
				}
			}
			};
			Thread t = new Thread(r);
			t.start();
		}
	}
	
	public void pennyDropBankDetailsSaveSchedular() {
		
		logger.info("Started pennyDropBankDetailsSaveSchedular:::::::::::::::::::::");
		List<SalesForceStatusRespectToTable> pendingList = salesForceStatusRespectToTableRepository
				.getListBySalesforcePushByPaymentTable(false,PaymentTableName.PENNY_DORP_BANKDETAILSSAVE.name());

		logger.info("Payment pennyDropBankDetailsSave due Size:::::::::::::::::::::::::::::::{}",pendingList.size());
		for (SalesForceStatusRespectToTable entiy : pendingList) {
			Runnable r = () -> {
				if (entiy.getPamymentTable().equals(PaymentTableName.PENNY_DORP_BANKDETAILSSAVE.name())) {
					BankDetailsSave bankDetailsSave = bankDetailsSaveRepository.findByCustomerId(entiy.getCustomerId());
					SalesForceResponsePacket sfResponse = salesforceServiceImpl.saveBankDetails(bankDetailsSave);
					if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
						entiy.setPushMsg(OrderStatus.SUCCESS);
						entiy.setSalesforcePush(true);
						bankDetailsSave.setSalesForceStatusRespectToTable(entiy);
						bankDetailsSaveRepository.save(bankDetailsSave);
						logger.info("BankDetailsSave salesforce done with dib :: {}",entiy);
					}else {
						logger.info("BankDetailsSave salesforce failed with dib :: {}",entiy);
					}
				}
			};
			Thread t = new Thread(r);
			t.start();
		}
	}
	
	public void sipSchedular() {
		
		logger.info("Started sipSchedular:::::::::::::::::::::");
		List<SalesForceStatusRespectToTable> pendingList = salesForceStatusRespectToTableRepository
				.getListBySalesforcePushBySIP(false,PaymentTableName.SIP.name());

		logger.info("Payment SIP due Size:::::::::::::::::::::::::::::::{}",pendingList.size());
		for (SalesForceStatusRespectToTable entiy : pendingList) {
			Runnable r = () -> {
				if (entiy.getPamymentTable().equals(PaymentTableName.SIP.name())) {
					Sip sip = sipRepository.findById(entiy.getCustomerId()).get();
					SalesForceResponsePacket sfResponse = salesforceServiceImpl.pushSip(sip);
					if (sip.getStatus().contains(MonexoConstant.SIP_SUBMITTED) && 
							(!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) ) {
						entiy.setPushMsg(OrderStatus.SUCCESS);
						entiy.setSalesforcePush(true);
						sip.setSalesForceStatusRespectToTable(entiy);
						sipRepository.save(sip);
						try {
							String os = userDetailRepository.findByCustomerId(sip.getCustomerRecordId()).getOsType();
							AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
							logger.info("Appsfly sipSchedular Request entered: ");
							appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
							appsFlyRequest.setCustomerId(sip.getCustomerRecordId());
							appsFlyRequest.setEvent(MonexoConstant.AF_SIP);
							appsFlyRequest.setRevenue(String.valueOf(sip.getNach_debit().getAmount_maximum()));
							logger.info("AppsflysipSchedular exited: ");
							appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
							logger.info("Appsfly sipSchedular Request: {}",appsFlyRequest);						
							logger.info("sip salesforce done with dib :: {}",entiy);
						}
						catch(Exception e) {
							logger.info("sip salesforce failed with dib :: {}",entiy);
						}
						
					UserDetails user = this.userDetailRepository.findByCustomerId(sip.getCustomerRecordId());
						if(user!= null) {
							 if(user.getReferBy() != null) {
								try {
										FlyyRequest flyyRequest = new FlyyRequest();
										logger.info("Flyy partner_sip Request entered:");
										flyyRequest.setExt_user_id(user.getReferBy());
										flyyRequest.setEvent_key(MonexoConstant.PARTNER_SIP);
										flyyRequest.setEvent_data(" { \"amount\" : "+ Double.parseDouble(String.valueOf(sip.getNach_debit().getAmount_maximum())) + "}");
										logger.info("Flyy partner_sip Request exited: ");
										logger.info("Event Trigger for Flyy data partner_sip: " + flyyRequest);
										flyyTriggerService.flyyTrigger(flyyRequest);
								} catch (Exception e) {
									logger.error("Error for partner_sip Flyy event trigger " + e.getMessage() + "  " + e);
								}
							 }	
						}
					}else {
							logger.info("sip salesforce failed with dib :: {}",entiy);
					}
				}
			};
			Thread t = new Thread(r);
			t.start();
		}
	}

	public void upiSipSchedular() {
		logger.info("Started sipSchedular:::::::::::::::::::::");
		try {
			//get data from upiStorage_mandnate_data table where resp =approved
			LocalDate today=LocalDate.now();
			int tdy=today.getDayOfMonth();
			List <UpiStorageMandateData> upidataResp= upiStorageMandateDataRepo.getExecuteListbyApproved(Constants.approved,tdy);
			logger.info("UPI approved mandate size:::::::::::::::::::::::::::::::{}",upidataResp.size());
			 
//			String tdy=String.valueOf(day);
			for (UpiStorageMandateData upi: upidataResp) {
				//get sip_toggle enabled customers
				SipToggle sipToggleResp=sipToggleRepository.getByCustomerId(upi.getCustomerId(),true);  
				if(sipToggleResp != null) {///chk releated to revoke
					int presDay=upi.getPresentationOn();
					logger.info("integer presDate "+presDay);
					
					LocalDate presStartdate= upi.getValidityStart().plusDays(2);
					LocalDate presEndDate = upi.getValidityEnd().plusDays(2);  //from db end date // upi.getValidityEnd() //set end date onemnth less
					
					//for executeMandate
					if (today.isAfter(presStartdate) && !(today.isAfter(presEndDate))){
					 		logger.info("SIP_UPI Execute Mandate request::",upi);		
					 		ResponsePacket<Object> executeRes =sipServiceImpl.executeMandate(upi);
					 		logger.info(" sipServiceImpl.executeMandate(upi) response ::"+executeRes);
					}else {
						logger.info(" execute day condition  failed");
					}
				}else {
					logger.info("call revoke mandate");
				}
			}
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	public void upiSipPreDebtSchedular() {
		logger.info("Started sipSchedular:::::::::::::::::::::");
		try {
			//get data from upiStorage_mandnate_data table where resp =approved
			LocalDate today=LocalDate.now();
			int tdy=today.getDayOfMonth();
			List <UpiStorageMandateData> upidataResp= upiStorageMandateDataRepo.getNotifyListbyApproved(Constants.approved,tdy);
			logger.info("UPI approved mandate size:::::::::::::::::::::::::::::::{}",upidataResp.size());
			LocalDate predebtdate=today.plusDays(2);
			for (UpiStorageMandateData upi: upidataResp) {
				//get sip_toggle enabled customers
				SipToggle sipToggleResp=sipToggleRepository.getByCustomerId(upi.getCustomerId(),true);
				if(sipToggleResp != null) {
					
					int notifyDay=upi.getNotificationDate();
					logger.info("integer presDate "+notifyDay);
					LocalDate presStartdate = upi.getValidityStart();
					LocalDate presEndDate = upi.getValidityEnd();
					
					//predebt notification
					if(predebtdate.isAfter(presStartdate) && !(predebtdate.isAfter(presEndDate))){
						logger.info("SIP_UPI predebit notification request ::{}", upi);
						ResponsePacket<Object> predebtRes = sipServiceImpl.predebitNotification(upi);
				 		logger.info("sipServiceImpl.predebitNotification(upi) response ::::"+predebtRes);
					}else {
						logger.info(" predebt day condition failed");	
					}
				}else {
					logger.info("sipToggleResp is null");
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	@Scheduled(cron="0 50 23 * * *")
	public void getApiLogsSchedular() {
			logger.info("Started apiLogsSchedular:::::::::::::::::::::"); 
			
			Integer sipPass = 0;
			Integer sipFail = 0;			
			Integer cashfreePass = 0;
			Integer cashfreeFail = 0;
			
			Date endDate  = new Date();
            Calendar c = Calendar.getInstance();
            c.setTime(endDate);
            c.add(Calendar.DATE, -1);
            Date startDate = c.getTime();
           
			Map<String, Object> templateObject = new HashMap<>();
			templateObject.put("name"," " + "Team");
			templateObject.put("apilogs",true);
	    
			List<ApiLogs> PennydropResult = apiLogsRepository.getApiLogsByApiType(startDate, endDate, "Pennydrop");
			List<ApiLogs> PennydropPass = apiLogsRepository.getApiLogsByApiTypeAndResult(startDate, endDate, "Pennydrop",true);
			List<ApiLogs> PennydropFail = apiLogsRepository.getApiLogsByApiTypeAndResult(startDate, endDate, "Pennydrop",false);
			List<String> limitExceedCid = cashfreeBankRepository.getAtmptExceeded(startDate, endDate);
			
			templateObject.put("tryCountPennydrop",PennydropResult!=null ? PennydropResult.size() : 0);
			templateObject.put("tryCidPennydrop",(PennydropResult!=null && PennydropResult.size()!= 0) ? PennydropResult.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("sucCountPennydrop",PennydropPass != null ? PennydropPass.size() : 0);
			templateObject.put("sucCidPennydrop",(PennydropPass!=null && PennydropPass.size()!= 0) ? PennydropPass.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("failCountPennydrop",PennydropFail !=null ? PennydropFail.size() : 0);
			templateObject.put("failCidPennydrop",(PennydropFail !=null && PennydropFail.size()!= 0) ? PennydropFail.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("limitExceedCount",limitExceedCid !=null ? limitExceedCid.size() : 0);
			templateObject.put("limitExceedCID",(limitExceedCid !=null && limitExceedCid.size()!= 0) ? limitExceedCid : " [ none ] ");

			List<ApiLogs> adharuploadResult = apiLogsRepository.getApiLogsByApiType(startDate, endDate, "adharupload");
			List<ApiLogs> adharuploadPass = apiLogsRepository.getApiLogsByApiTypeAndResult(startDate, endDate, "adharupload",true);
			List<ApiLogs> adharuploadFail = apiLogsRepository.getApiLogsByApiTypeAndResult(startDate, endDate, "adharupload",false);
			
			templateObject.put("tryCountAdharUpload",adharuploadResult != null ? adharuploadResult.size() : 0);
			templateObject.put("tryCidAdharUpload", (adharuploadResult != null && adharuploadResult.size()!= 0) ? adharuploadResult.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("sucCountAdharUpload",adharuploadPass!=null ? adharuploadPass.size() : 0);
			templateObject.put("sucCidAdharUpload",(adharuploadPass!=null && adharuploadPass.size()!= 0) ? adharuploadPass.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("failCountAdharUpload",adharuploadFail != null ? adharuploadFail.size() : 0);
			templateObject.put("failCidAdharUpload",(adharuploadFail != null && adharuploadFail.size()!= 0) ? adharuploadFail.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
		
			
			Set<SalesForceStatusRespectToTable> sipPassCid = new HashSet<SalesForceStatusRespectToTable>();
			Set<SalesForceStatusRespectToTable> sipFailCid = new HashSet<SalesForceStatusRespectToTable>();
			List<ApiLogs> sipLog = apiLogsRepository.getApiLogsByApiType(startDate, endDate, "createSip");
			
			logger.info("apiLogsSchedular siplogSize --------> {}", sipLog.size()); 
			if(sipLog != null && !sipLog.isEmpty()) {
				for (ApiLogs apiLogs : sipLog) {
					SalesForceStatusRespectToTable sipData = salesForceStatusRespectToTableRepository.getByCustomerIdAndTableName(apiLogs.getCustomerId(),"SIP");
					if(sipData != null) {
						if(sipData.getPushMsg().name().equalsIgnoreCase("SUCCESS")) {
							sipPass++;
							sipPassCid.add(sipData);
						}else {
							sipFail++;
							sipFailCid.add(sipData);
						}
					}
				}
			}
			
			templateObject.put("tryCountSip",sipLog != null ? sipLog.size() : 0);
			templateObject.put("tryCidSip",(sipLog != null && sipLog.size()!= 0) ? sipLog.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("sucCountSip",sipPass);
			templateObject.put("sucCidSip",(sipPassCid!=null  && sipPassCid.size()!= 0) ? sipPassCid.stream().map(SalesForceStatusRespectToTable::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("failCountSip",sipFail);
			templateObject.put("failCidSip",(sipFailCid!=null  && sipFailCid.size()!= 0) ? sipFailCid.stream().map(SalesForceStatusRespectToTable::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			
			Set<SalesForceStatusRespectToTable> cashfreePassCid = new HashSet<SalesForceStatusRespectToTable>();
			Set<SalesForceStatusRespectToTable> cashfreeFailCid = new HashSet<SalesForceStatusRespectToTable>();
			List<ApiLogs> cashFreeLog = apiLogsRepository.getApiLogsByApiType(startDate, endDate, "cashfree");
			
			logger.info("apiLogsSchedular cashFreeLog --------> {} ",cashFreeLog.size());
			if(cashFreeLog != null && !cashFreeLog.isEmpty()) {
				
				for (ApiLogs apiLogs : cashFreeLog) {
					SalesForceStatusRespectToTable cashfreeData = salesForceStatusRespectToTableRepository.getByCustomerIdAndTableName(apiLogs.getCustomerId(),"CASHFREE_FUNDTRANSFER");
					if(cashfreeData != null) {
						if(cashfreeData.getPushMsg().name().equalsIgnoreCase("SUCCESS")) {
							cashfreePass++;
							cashfreePassCid.add(cashfreeData);
						}else {
							cashfreeFail++;
							cashfreeFailCid.add(cashfreeData);
						}
					}	
				}
			}	
			templateObject.put("tryCountCashfree",cashFreeLog != null ? cashFreeLog.size() : 0);
			templateObject.put("tryCidCashfree",(cashFreeLog != null && cashFreeLog.size()!= 0) ? cashFreeLog.stream().map(ApiLogs::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("sucCountCashfree",cashfreePass);
			templateObject.put("sucCidCashfree",(cashfreePassCid!=null  && cashfreePassCid.size()!= 0) ? cashfreePassCid.stream().map(SalesForceStatusRespectToTable::getCustomerId).collect(Collectors.toList()) : " [ none ] ");
			templateObject.put("failCountCashfree",cashfreeFail);
			templateObject.put("failCidCashfree",(cashfreeFailCid!=null  && cashfreeFailCid.size()!= 0) ? cashfreeFailCid.stream().map(SalesForceStatusRespectToTable::getCustomerId).collect(Collectors.toList()) : " [ none ] ");

			try {
					emailServiceImpl.sendApiLogsMail(templateObject,"techsupport@monexo.co");
			} catch (Exception e) {
				logger.info("apiLogsSchedular Email Error ::: {}" , e);
			}
 
			logger.info("Completed apiLogsSchedular:::::::::::::::::::::");
	
	
	}

	@Transactional
 	public void quizBackup() {
		
 		LocalDate localDate = LocalDate.now().minusDays(1);
         DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String endDate=localDate.format(dtf);
         try {
        	 List<QuizData> quizData=this.quizDataRepository.getQuizDatabyEndDate(endDate);
        	 logger.info("quiz data size ::: {}",quizData.size());
             logger.info("quiz data ::: {}",quizData);
             if(!quizData.isEmpty()) {
		         List<HistoryQuizData> historyQuizData =new ArrayList<HistoryQuizData>();
		         for(QuizData qd:quizData)
		         {
		        	 HistoryQuizData hqd=new HistoryQuizData();
		        	 
		        	 hqd.setAnswers(qd.getAnswers());
		        	 hqd.setEnd_date(qd.getEnd_date());
		        	 hqd.setOption_1(qd.getOption_1());
		        	 hqd.setOption_2(qd.getOption_2());
		        	 hqd.setOption_3(qd.getOption_3());
		        	 hqd.setOption_4(qd.getOption_4());
		        	 hqd.setQuestion(qd.getQuestion());
		        	 hqd.setQuiz_id(qd.getQuizId());
		        	 hqd.setStart_date(qd.getStart_date());
		        	 hqd.setUserType(qd.getUserType());
		        	 historyQuizData.add(hqd);
		        	 
		         }
		         logger.info("history quiz data ::: {}",historyQuizData);
		         this.historyQuizRepository.saveAll(historyQuizData);
		         logger.info("quiz data saves in history table");
	        
	        
	             this.quizDataRepository.deleteByEndDate(endDate);
	             logger.info("quizData table cleared ");
	         }else {
	         	logger.info("no data available");
	         }
         }
         catch(Exception e) {
        	 logger.info("savehistory Error Message :: {} Error ::{}",e.getMessage(),e);
         }
        
 	}
	 @Transactional
	 public void quizRespBackup() {
	 	try {
	 		 LocalDate localDate = LocalDate.now().minusDays(1);
	         DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
	         String endDate=localDate.format(dtf);
	         
	         List<QuizResponseEntity> quizData=this.quizResponseRepository.getQuizRespData(endDate);
	         logger.info("quiz response :::: {}",quizData);
	         if(!quizData.isEmpty()) {
		         List<HistoryQuizResponseEntity> historyQuizResp =new ArrayList<HistoryQuizResponseEntity>();
		         for(QuizResponseEntity qd:quizData)
		         {
		        	 HistoryQuizResponseEntity hqd=new HistoryQuizResponseEntity();
		        	 
		        	 hqd.setResponse(qd.getResponse());
		        	 hqd.setQuestion(qd.getQuestion());
		        	 hqd.setUserType(qd.getUserType());
		        	 hqd.setCustomer_id(qd.getCustomer_id());
		        	 hqd.setEndDate(qd.getEndDate());
		        	 hqd.setStartDate(qd.getStartDate());
		        	 hqd.setQuiz_id(qd.getQuiz_id());
		        	 
		        	 historyQuizResp.add(hqd);
		         }
		         logger.info("quiz response ************ {}",historyQuizResp);
		         this.historyquizResponseRepository.saveAll(historyQuizResp);
		         logger.info("quiz response saves in history table");
		         
		         this.quizResponseRepository.deleteByEndDate(endDate);
		                 logger.info("quizResponse table cleared ");
             }else {
             	logger.info("no data available");
             }
	 	}
	 	catch(Exception e) {
	 		logger.info("historyquizResp Error Message :: {} Error ::{}",e.getMessage(),e);
	 	}
	 }

	 @Transactional
	public void surveyBackup() {
		// TODO Auto-generated method stub
		LocalDate localDate = LocalDate.now().minusDays(1);
        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
       String endDate=localDate.format(dtf);
        try {
       	 List<SurveyData> surveyData=this.surveyDataRepository.getSurveyDatabyEndDate(endDate);
       	 logger.info("survey data size ::: {}",surveyData.size());
            logger.info("survey data ::: {}",surveyData);
            if(!surveyData.isEmpty()) {
		         List<HistorySurveyData> historySurveyData =new ArrayList<HistorySurveyData>();
		         for(SurveyData sd:surveyData)
		         {
		        	 HistorySurveyData hsd=new HistorySurveyData();
		        	 
		        	 hsd.setEnd_date(sd.getEnd_date());
		        	 hsd.setOption_1(sd.getOption_1());
		        	 hsd.setOption_2(sd.getOption_2());
		        	 hsd.setOption_3(sd.getOption_3());
		        	 hsd.setOption_4(sd.getOption_4());
		        	 hsd.setQuestion(sd.getQuestion());
		        	 hsd.setSurveyId(sd.getSurveyId());
		        	 hsd.setStart_date(sd.getStart_date());
		        	 hsd.setUserType(sd.getUserType());
		        	 historySurveyData.add(hsd);
		        	 
		         }
		         logger.info("history survey data ::: {}",historySurveyData);
		         this.historySurveyRepository.saveAll(historySurveyData);
		         logger.info("survey data saves in history table");
	        
	        
	             this.surveyDataRepository.deleteByEndDate(endDate);
	             logger.info("surveyData table cleared ");
	         }else {
	         	logger.info("no data available");
	         }
        }
        catch(Exception e) {
       	 logger.info("savehistory Error Message :: {} Error ::{}",e.getMessage(),e);
        }
	}
	@Transactional
	public void surveyRespBackup() {
		// TODO Auto-generated method stub
		 LocalDate localDate = LocalDate.now().minusDays(1);
         DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
         String endDate=localDate.format(dtf);
         try {
         List<SurveyResponseEntity> SurveyRespData=this.surveyResponseRepository.getSurveyRespData(endDate);
         logger.info("survey response :::: {}",SurveyRespData);
         if(!SurveyRespData.isEmpty()) {
	         List<HistorySurveyResponseEntity> historySurveyResp =new ArrayList<HistorySurveyResponseEntity>();
	         for(SurveyResponseEntity sd:SurveyRespData)
	         {
	        	 HistorySurveyResponseEntity hsd=new HistorySurveyResponseEntity();
	        	 
	        	 hsd.setResponse(sd.getResponse());
	        	 hsd.setQuestion(sd.getQuestion());
	        	 hsd.setUserType(sd.getUserType());
	        	 hsd.setCustomer_id(sd.getCustomer_id());
	        	 hsd.setEndDate(sd.getEndDate());
	        	 hsd.setStartDate(sd.getStartDate());
	        	 hsd.setSurveyId(sd.getSurveyId());
	        	 
	        	 historySurveyResp.add(hsd);
	         }
	         logger.info("survey response ************ {}",historySurveyResp);
	         this.historySurveyRespRepository.saveAll(historySurveyResp);
	         logger.info("survey response saves in history table");
	         
	         this.surveyResponseRepository.deleteByEndDate(endDate);
	                 logger.info("surveyResponse table cleared ");
         }else {
         	logger.info("no data available");
         }
 	}
 	catch(Exception e) {
 		logger.info("historysurveyResp Error Message :: {} Error ::{}",e.getMessage(),e);
 	}
	}
	
	public void paymentLinkResponse() {
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, -30);;
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd' 'HH:mm:ss");
			String expiredate = sdf.format(calendar.getTime());
			
			List<OrderDetails> paymentData = orderDetailsRepository.findOrderStatus(expiredate);
			if(paymentData.size() != 0) {
				logger.info("paymentData res "+ paymentData.size());
				logger.info("paymentData res "+ paymentData);
				for(OrderDetails od : paymentData) {
					logger.info("paymentData res "+ od);
					String orderStatus = od.getOrderStatus().name();
					
					boolean success = false;
					boolean failed = false;
					
					if(orderStatus.equals("SUCCESS")) {
						success = true;
					}else if(orderStatus.equals("FAILED") || orderStatus.equals("USER_DROPPED")) {
						failed = true;
					}
					UserDetails partnerData = userDetailRepository.findByCustomerId(od.getPartnerId());
					String clientName = userDetailRepository.findNameByCustomerId(od.getCustomerId());
					
					Map<String, Object> templateObject = new HashMap<>();
					templateObject.put("partnerName", " "+partnerData.getFullName()+",");
					templateObject.put("clientName", " "+clientName+" ");
					templateObject.put("investmentAmount",od.getOrderAmount() );
					templateObject.put("transactionDate", od.getUpdateDate());
					templateObject.put("success", success);
					templateObject.put("failed", failed);
					templateObject.put("orderId", od.getOrderId() );
					try {
						emailServiceImpl.sendPaymentLinkResponse(templateObject,orderStatus,partnerData.getEmail());
					} catch (MessagingException e) {
						logger.info("Error :: {} sendPaymentLinkResponse Email Error :: {}", e.getMessage(),e);
					}
				}
				
			}else {
				logger.info("no data available");
			}
		}catch(Exception e) {
			logger.info("paymentLinkResponse Error Message :: {} Error ::{}",e.getMessage(),e);
		}
	}

	public void panVerifyReport() {
		LocalDate localDate = LocalDate.now().minusDays(1);
        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String yesDate=localDate.format(dtf);
        logger.info("yesDate :::::"+yesDate);
		try {
			List<PanDetails> pandetails=panRepository.findByFlag(false,yesDate);
			System.out.println("pandetails  ::::::::::::::::::"+pandetails);
			if(!pandetails.isEmpty()) {
				
				String yesDay = localDate.getDayOfMonth() 
								+ MonexoConstant.UNDERSCORE 
								+ localDate.getMonth() 
								+ MonexoConstant.UNDERSCORE 
								+ localDate.getYear();
				String profileName = null;
				if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
				String fileName = "D:\\"+MonexoConstant.PAN_VERIFIED_CUSTOMERS
									+ MonexoConstant.UNDERSCORE 
									+profileName
									+ MonexoConstant.UNDERSCORE 
									+ yesDay  
									+ MonexoConstant.XLSX;
				logger.info("FileName :: {} ", fileName);
				
				System.setProperty("javax.xml.transform.TransformerFactory",
					"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				XSSFWorkbook workbook = new XSSFWorkbook();
	        	XSSFSheet sheet = workbook.createSheet("PAN_Verified_Customer_Details");
	        	
	        	Map<String, Object[]> data =new LinkedHashMap<String, Object[]>();
	        	int i = 1;
	        	data.put("1", new Object[]{"S.No","PAN","Name","Phone_Number","Email","Created_Date"});
				for(PanDetails pd : pandetails) {
					data.put(String.valueOf(i+1), new Object[]{
							i+"",
							pd.getPan(),
							pd.getFullName(),
							pd.getMobile(),
							pd.getEmail(),
							pd.getCreateDate()
					});
					i++;
				}
				Set<String> keySet= data.keySet();
				int rownum = 0;
				for(String key: keySet) {
					Row row = sheet.createRow(rownum++);
					Object[] objArr = data.get(key);
					int cellNum = 0;
					for(Object obj : objArr){
						System.out.println("obj :::::::"+obj);
						Cell cell = row.createCell(cellNum++);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof Date)
							cell.setCellValue((Date)obj);
					}
					try {
						FileOutputStream out = new FileOutputStream(new File(fileName));
						System.out.println("file out initiated");
						workbook.write(out);
						out.close();
						System.out.println("file out closed");
					}catch(Exception ex) {
						logger.info("error file out {}",ex.getMessage());
					}
				}
				if(new File(fileName).exists()) {
					if(profile.equalsIgnoreCase("prod")) {
						emailServiceImpl.sendPanVerifyReportMail(fileName, yesDay, true,"ganesh@momnexo.co","shaista@monexo.co");
					}else {
						emailServiceImpl.sendPanVerifyReportMail(fileName, yesDay, true, "techsupport@monexo.co");
					}
				}else {
					logger.info("File not Found {} ",fileName);
				}
				
			}else {
				logger.info("no data available");
			}
		}catch(Exception e) {
			logger.info("Error panVerifyReport e-mail::: {}",e.getMessage());
		}
		
	}
	
	public void multipleSipPresReport() {
		try {
			LocalDate localDate = LocalDate.now().plusDays(1);
			logger.info("multipleSipPresReport localdate ::: "+localDate);
			int day = localDate.getDayOfMonth();
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyy");
			String presDate = localDate.format(dtf);
			
			DateTimeFormatter dtf1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			String settleDate = localDate.format(dtf1);
			
			LocalDate sDate = localDate.minusDays(2);
			logger.info("first presDate :::"+sDate);
			
//			Date sipDate = new SimpleDateFormat("yyyy-MM-dd").parse(sDate.toString()); ;
			
//			String[] sipToggle = sipToggleRepository.findbyPresDate(day, sipDate);
			List<MultipleSip> multipleSip = multipleSipRepo.findByPresDate(day, sDate);
			
			logger.info("multipleSip response from db  :::"+multipleSip);
			if(!multipleSip.isEmpty()) {
				int j = 0;
				for(MultipleSip mSip : multipleSip) {
					LocalDate eDate = mSip.getEndDate().plusDays(2);
 					logger.info("multipleSipPresReport SIP Enddate ::: "+eDate);
					if(localDate.isAfter(eDate)) {
						mSip.setStatus(MonexoConstant.SIP_MATURED);	
						multipleSip.set(j,mSip);
					}
					j++;
				}
				//save matured SIPs in db
				multipleSipRepo.saveAll(multipleSip);
				
				//send mail functionality
				String presDay = localDate.getDayOfMonth() 
								+ MonexoConstant.UNDERSCORE 
								+ localDate.getMonth() 
								+ MonexoConstant.UNDERSCORE 
								+ localDate.getYear();
				String profileName = null;
				if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
				String fileName = sipRepPath+MonexoConstant.SIP_PRESENTATION_REPORT
									+ MonexoConstant.UNDERSCORE 
									+profileName
									+ MonexoConstant.UNDERSCORE 
									+ presDay  
									+ MonexoConstant.XLSX;
				logger.info("FileName :: {} ", fileName);
				
				System.setProperty("javax.xml.transform.TransformerFactory",
					"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				XSSFWorkbook workbook = new XSSFWorkbook();
	        	XSSFSheet sheet = workbook.createSheet("PAN_Verified_Customer_Details");
	        	
	        	Map<String, Object[]> data =new LinkedHashMap<String, Object[]>();
	        	int i = 1;
	        	data.put("1", new Object[]{"Customer_Code","Settlement Date","Transaction_Amount","Customer_Transaction_Ref_Number","UMRN_NUMBER"});
				for(MultipleSip ms : multipleSip) {
					boolean isEnabled = false;
					SipToggle sipStatus = sipToggleRepository.getByCustomerIdandSipType(ms.getCustomerId(), true, ms.getSipType());
					logger.info("sipStatus ::::::::::::"+sipStatus);
					if(sipStatus != null) {
						isEnabled = sipStatus.getSipEnable();
					}
					logger.info("sipStatus.getSipEnable() :::::::::::"+isEnabled);
					String sipTrnxnum = ms.getSipNum()+ms.getCustomerId()+presDate;
					if(ms.getStatus().equals(MonexoConstant.SIP_SUBMITTED) && isEnabled) {
						data.put(String.valueOf(i+1), new Object[]{
								"MONEXO",
								settleDate,
								ms.getSipAmount()+"",
								sipTrnxnum,
								ms.getMndtId()
						});
						i++;
					}
				}
				Set<String> keySet= data.keySet();
				int rownum = 0;
				for(String key: keySet) {
					Row row = sheet.createRow(rownum++);
					Object[] objArr = data.get(key);
					int cellNum = 0;
					for(Object obj : objArr){
						System.out.println("obj :::::::"+obj);
						Cell cell = row.createCell(cellNum++);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
						if(obj instanceof String)
							cell.setCellValue((String)obj);
					}
					try {
						FileOutputStream out = new FileOutputStream(new File(fileName));
						System.out.println("file out initiated");
						workbook.write(out);
						out.close();
						System.out.println("file out closed");
					}catch(Exception ex) {
						logger.info("error file out {}",ex.getMessage());
					}
				}
				if(new File(fileName).exists()) {
					if(profile.equalsIgnoreCase("prod")) {
						emailServiceImpl.sendPanVerifyReportMail(fileName, presDay, false,"vc@monexo.co","ganesh@monexo.co");
					}else {
						emailServiceImpl.sendPanVerifyReportMail(fileName, presDay, false,"techsupport@monexo.co","ganesh@monexo.co");
					}
				}else {
					logger.info("File not Found {} ",fileName);
				}
				
			}else {
				logger.info("no data available");
			}
		}catch(Exception e) 
		{
			logger.info("Error multipleSip Presentation Report:::::: "+e.getMessage(), e);
		}
		
	}
		
	public void preDebtMail(Integer tdy) {
		try {
			logger.info("schedular request presday :::::"+tdy);
			LocalDate ld = LocalDate.now();
			int[] predebtArr = {tdy+1, tdy+2};
			
			List<MultipleSIPMailDTO> dbResponse = multipleSipRepo.getBypresdate(predebtArr);
			logger.info("db response for multiple Sip:::::::"+dbResponse);
			int j = 1;
			for(MultipleSIPMailDTO mRes : dbResponse) {
				logger.info("no of email triggered::::::"+j);
				int i = j%10;
				if(i == 0) {
					try {
						Thread.sleep(60000);
					}catch(InterruptedException e) {
						logger.info("error on preDebtMail thread::::::::"+e.getMessage(),e);
					}
				}
				logger.info("email trigger functionality started::::::");
				LocalDate eDate = mRes.getEndDate().plusDays(2);
					logger.info("multipleSipPresReport SIP Enddate ::: "+eDate);
				if(ld.isAfter(eDate)) {
					logger.info("matured SIP data::::::::"+mRes);
					multipleSipRepo.updateSIP(mRes.getCustomerId(), mRes.getSipType());
				}else {
					DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					LocalDate presDate = ld.withDayOfMonth(mRes.getPresDate());
					String presDateStr = presDate.format(dtf);
					logger.info("mail data::::::::"+mRes);
					String subject = MonexoConstant.PREDEBT_SUBJECT;
					String to = mRes.getEmail();
					Map<String, Object> templateObject = new HashMap<>();
					templateObject.put("amount", mRes.getAmount());
					templateObject.put("presDate", presDateStr);
					templateObject.put("sipType", mRes.getSipType());
					if(mRes.getSipType().equalsIgnoreCase("Default")){
						templateObject.put("sipType","");
					}
					templateObject.put("name", mRes.getFullName());
					logger.info("emailServiceImpl.sendPreDebtMail()"+templateObject+" subject: "+subject+" to :"+to);
					
					emailServiceImpl.sendPreDebtMail(templateObject, subject, to);
				}
				j++;
			}
		}catch(Exception e) {
			logger.info("error on sending predebit mail:::::::"+e);
		}
		
	}
	
	public void sipStausMail(Date createDate) {
		
		try {
			logger.info("createDate::::"+createDate);
			
			String callsupport = appVersino.getCallSupportNumber();
			List<NachResponseMailDTO> sipNachRes = sipNachRepository.getNachresponseData(createDate);
			logger.info("sipNachRes :::::::::"+sipNachRes);
			int j = 1;
			if(sipNachRes.isEmpty() || sipNachRes.size() == 0 ) {
				logger.info("SIP nach response not updated in s3");
			}else {
				for(NachResponseMailDTO nachRes : sipNachRes) {
					logger.info("no of email triggered::::::"+j);
					int i = j%10;
					if(i == 0) {
						try {
							Thread.sleep(60000);
						}catch(InterruptedException e) {
							logger.info("error on preDebtMail thread::::::::"+e.getMessage(),e);
						}
					}
					logger.info("email trigger functionality started::::::");
				
					String subject = null;
					Map<String, Object> templateObject = new HashMap<>();
					if(nachRes.getStatus().equals("REALISED")) {
						subject = MonexoConstant.SIP_SUCCESS_SUBJECT;
						templateObject.put("success", true);
						templateObject.put("failure", false);
					}else {
						subject = MonexoConstant.SIP_FAILURE_SUBJECT;
						templateObject.put("success", false);
						templateObject.put("failure", true);
					}
					templateObject.put("name", nachRes.getFullName());
					templateObject.put("sipType", nachRes.getSipType());
					if(nachRes.getSipType().equalsIgnoreCase("Default")){
						templateObject.put("sipType","");
					}
					templateObject.put("amount", nachRes.getSipAmount());
					templateObject.put("date", nachRes.getTransactionDate());
					templateObject.put("callSupport", callsupport);
					emailServiceImpl.sendSipStatusMail(templateObject, subject, nachRes.getEmail());
					j++;
				}
			}
			
		}catch(Exception e) {
			logger.info("error on sending sip paymentstatus mail:::::::"+e, e.getMessage());
		}
	}

}
