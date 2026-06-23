package com.monexo.controller;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.HistoryQuizData;
import com.monexo.repository.HistoryQuizRepository;
import com.monexo.repository.QuizDataRepository;
import com.monexo.service.UserService;
import com.monexo.serviceimpl.SchedularService;
@RestController
public class SchedularController {

	private static final Logger logger = LogManager.getLogger(SchedularController.class);
	
	@Autowired
	private SchedularService schedularService;
	
	@Autowired
	UserController userController;
	
	@Autowired
	UserService userService;
	
	
	

	@Scheduled(cron = "0 * * * * *")
	public void scheduleCashFreeFundTransfer() {
		
		try {
			logger.info("CashFreeFundTransfer Schedular Call Time :::::::::::::::::::{}",new Date());
			schedularService.cashFreeFundTransferSchedular();
		} catch (Exception e) {
			logger.error("Error :: {} CashFreeFundTransfer Schedular  ::: {}",e,e.getMessage());
		}
	    
	}
	@Scheduled(cron = "0 * * * * *")
	public void schedulePennyDropBankDetailsSave() {
		
		try {
			logger.info("PennyDropBankDetailsSave Schedular Call Time :::::::::::::::::::{}",new Date());
			schedularService.pennyDropBankDetailsSaveSchedular();
		} catch (Exception e) {
			logger.error("Error :: {} PennyDropBankDetailsSave Schedular  ::: {}",e,e.getMessage());
		}
	    
	}
	@Scheduled(cron = "0 * * * * *")
	public void scheduleSIP() {
		
		try {
			logger.info("SIP Schedular Call Time :::::::::::::::::::{}",new Date());
			schedularService.sipSchedular();
		} catch (Exception e) {
			logger.error("Error :: {} SIP Schedular  ::: {}",e,e.getMessage());
		}
	    
	}

//	@Scheduled(cron = "0 * * * * ?") uncomment when test predebt & execute
	public void  schedularUpiSip() {
		try {
			logger.info("UPI SIP Schedular Call Time :::::::::::::::::::{}",new Date());
			schedularService.upiSipSchedular();
		} catch (Exception e) {
			logger.error("Error :: {} UPI SIP Schedular  ::: {}",e,e.getMessage());
		}
	}
	@Scheduled(cron = "0 0 1 * * *")
	public void  partnerIos() {
		try {
			logger.info("getSegementByUser Request Packet :: {}");
			userController.partnerIos();
		}catch (Exception e) {
			logger.info("partnerIos Error Message :: {} Error ::{}",e.getMessage(),e);
		}		
	}
	
	@Scheduled(cron = "0 10 1 * * *")
	public void partnerAndroid() {
		try {
			logger.info("partnerAndroid Request Packet :: {}");
			userController.partnerAndroid();
		}catch (Exception e) {
			logger.info("partnerAndroid Error Message :: {} Error ::{}",e.getMessage(),e);
		}		
	}

	@Scheduled(cron = "0 20 1 * * *")
	public void investerIos() {
		try {
			logger.info("investerIos Request Packet :: {}");
			userController.investerIos();
		}catch (Exception e) {
			logger.info("investerIos Error Message :: {} Error ::{}",e.getMessage(),e);
		}		
	}

	@Scheduled(cron = "0 30 1 * * *")
	public void investerAndroid() {
		try {
			logger.info("investerAndroid Request Packet :: {}");
			userController.investerAndroid();
		}catch (Exception e) {
			logger.info("investerAndroid Error Message :: {} Error ::{}",e.getMessage(),e);
		}		
	}
	
	@Scheduled(cron = "0 0 1 * * *")//0 0 1 * * *
	public void  dailyInvesterReport() {
		logger.info("dailyInvesterReport scheduler Enterd");
		userController.dailyInvesterReport();		
		logger.info("dailyInvesterReport scheduler Exited");
	}
	
	@Scheduled(cron = "0 0 9 1 * ?")
	public void  monthlyInvesterReport() {
		logger.info("monthlyInvesterReport scheduler Enterd");
		userController.monthlyInvesterReport();		
		logger.info("monthlyInvesterReport scheduler Exited");
	}
	
// cron job for sent quiz/survey report mail to monexo 
	@Scheduled(cron = "0 1 0 * * *")
	public void surveyInvestorReport(){
		
		logger.info("surveyInvestorReport scheduler Enterd");
		userService.surveyInvestorReport();
		logger.info("surveyInvestorReport scheduler Exited");
	}
	@Scheduled(cron = "0 1 0 * * *")
	public void surveyPartnerReport(){
		
		logger.info("surveyPartnerReport scheduler Enterd");
		userService.surveyPartnerReport();
		logger.info("surveyPartnerReport scheduler Exited");
	}
	@Scheduled(cron = "0 2 0 * * *")
	public void quizInvestorReport(){
		
		logger.info("quizInvestorReport scheduler Enterd");
		userService.quizInvestorReport();
		logger.info("quizInvestorReport scheduler Exited");
	}
	@Scheduled(cron = "0 2 0 * * *")
	public void quizPartnerReport(){
		
		logger.info("quizPartnerReport scheduler Enterd");
		userService.quizPartnerReport();
		logger.info("quizPartnerReport scheduler Exited");
	}

//cron job written for backup quiz qn & resp after the evnt completed
	@Scheduled(cron = "30 2 0 * * *")
	public void quizBackup(){
		
		logger.info("quizBackup scheduler Enterd");
		schedularService.quizBackup();
		logger.info("quizReport scheduler Exited");
	}
	@Scheduled(cron = "30 2 0 * * *")
	public void quizRespBackup(){
		
		logger.info("quizRespBackup scheduler Enterd");
		schedularService.quizRespBackup();
		logger.info("quizRespReport scheduler Exited");
	}
	@Scheduled(cron = "30 1 0 * * *")
	public void surveyBackup(){
		
		logger.info("surveyBackup scheduler Enterd");
		schedularService.surveyBackup();
		logger.info("surveyBackup scheduler Exited");
	}
	@Scheduled(cron = "30 1 0 * * *")
	public void surveyRespBackup(){
		
		logger.info("surveyRespBackup scheduler Enterd");
		schedularService.surveyRespBackup();
		logger.info("surveyRespBackup scheduler Exited");
	}
	
	@Scheduled(cron = "0 */30 * * * *")
	public void paymentLinkResponse(){
	
		logger.info("paymentLinkResponse scheduler Enterd");
		schedularService.paymentLinkResponse();
		logger.info("paymentLinkResponse scheduler Exited");		
	}
	@Scheduled(cron = "0 0 3 * * *")
	public void panVerifyReport() {
		
		logger.info("panVerifyReport scheduler Enterd");
		schedularService.panVerifyReport();
		logger.info("panVerifyReport scheduler Exited");
	}
	
//	@Scheduled(cron = "0 0 17 * * *")
	public void multipleSipPresReport() {
		logger.info("multipleSipPresReport schedular entered ");
		schedularService.multipleSipPresReport();
		logger.info("multipleSipPresReport schedular exited ");
	}
	
//	@Scheduled(cron = "0 0 11 * * *")
	public void getDatafromExcel() {
		logger.info("multipleSipPresReport schedular entered ");
		DateTimeFormatter df = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		String tdy = df.format(LocalDate.now());
		userController.getExcelData(tdy) ;
		logger.info("multipleSipPresReport schedular exited ");
	}
	
	@Scheduled(cron = "0 0 12 * * *") //confirm cron time with ganesh
	public void predebtMail() {
		logger.info("predebtMail request entered");
		LocalDate ld = LocalDate.now();
		schedularService.preDebtMail(ld.getDayOfMonth()); 
		logger.info("preDebtMail request exited");
	}
	
	@Scheduled(cron = "0 30 12 * * *") //confirm cron time with ganesh
	public void sipstatusMail() {
		try {
			logger.info("sipstatusMail request entered");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String dateStr = sdf.format(new Date());
			Date date = sdf.parse(dateStr);
			schedularService.sipStausMail(date);
			logger.info("sipstatusMail request exited");
		}catch(Exception e) {
			logger.info("sipstatusMail error::::::: "+e.getMessage(),e );
		}
		
	}
}