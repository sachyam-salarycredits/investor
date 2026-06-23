package com.monexo.serviceimpl;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailParseException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import com.monexo.config.MonexoConstant;
import com.monexo.repository.AppVersionRepository;

@Service
public class EmailServiceImpl {

	@Autowired
    private JavaMailSender emailSender;
	
	@Value("${spring.mail.username}")
	private String mailUserName;
	
	@Value("${template.img.verify.g-play}")
	private String gPlay;
	
	@Value("${template.img.verify.i-play}")
	private String iPlay;
	
	@Value("${template.img.verify.monexo-logo}")
	private String monexoLogo;
	
	@Value("${template.img.verify.twitter}")
	private String twitter;
	
	@Value("${template.img.verify.instagram}")
	private String instagram;
	
	@Value("${template.img.verify.linkedin}")
	private String linkedin;
	
	@Value("${template.img.verify.facebook}")
	private String facebook;
	
	@Value("${template.img.verify.monexo-logo-partner}")
	private String monexoPartnerLogo;

    @Autowired
    private SpringTemplateEngine templateEngine;
    
    @Autowired
    private AppVersionRepository appVersino;
    
    @Autowired
    PdfEditingService pdfEditingService;
    
    
    @Value("${t-c.source-file-docx-1}")
	private String srcDocx1;
	@Value("${t-c.source-file-docx-2}")
	private String srcDocx2;
	
	@Value("${spring.profiles.active}")
	private String profile;
    
    private static final Logger logger = LogManager.getLogger(EmailServiceImpl.class);
    
    private void sendHtmlMessage( String subject, String htmlBody,String[] to) throws MessagingException {
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);
        helper.setFrom(mailUserName);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        emailSender.send(message);
    }
    
    
   public void sendOtpOrVerifyMail(Map<String, Object> templateModel,String userType,String ...to) throws MessagingException {
    	Runnable r = () -> {
    		try {
    			templateModel.put("gPlay", gPlay);
    			templateModel.put("iPlay", iPlay);
    			templateModel.put("monexoLogo", monexoLogo);
    			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
    			templateModel.put("callSupport", appVersino.getCallSupportNumber());
    			Context thymeleafContext = new Context();
    			thymeleafContext.setVariables(templateModel);
    			String htmlTemp = "";
    			if(userType != null && userType.equalsIgnoreCase("p")) {
    				htmlTemp = MonexoConstant.PARTNER_OTP_OR_VERIFY_MAIL_FILE_NAME;
    			}else {
    				htmlTemp = MonexoConstant.OTP_OR_VERIFY_MAIL_FILE_NAME;
    			}
    			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    			
    			String subject = null;
    			if(templateModel.get("subject").equals("verify")) {
    				subject = MonexoConstant.VERIFY_OTP_MAIL_SUBJECT;
    			}else if(templateModel.get("subject").equals("otp")) {
    				subject = MonexoConstant.SEND_OTP_MAIL_SUBJECT;    				
    			}
    			logger.info("Email Subject :: {} and To :: {}",subject ,to); 
    			sendHtmlMessage(subject, htmlBody,to);
    		} catch (MessagingException e) {
    			logger.info("Error :: {} sendOtpOrVerifyMail :: {}",e.getMessage() , e);   		
    		}
		};
		Thread t = new Thread(r);
		t.start();
    }
    
    	public void referByVerifyMail(Map<String, Object> templateModel,String ...to)
                throws MessagingException {
        	Runnable r = () -> {
        		try {
        			templateModel.put("gPlay", gPlay);
        			templateModel.put("iPlay", iPlay);
        			templateModel.put("monexoLogo", monexoLogo);
        			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
        			templateModel.put("callSupport", appVersino.getCallSupportNumber());
        			Context thymeleafContext = new Context();
        			thymeleafContext.setVariables(templateModel);
        			String htmlBody = templateEngine.process(MonexoConstant.REFER_BY_VERIFY_MAIL_FILE_NAME , thymeleafContext);
        			
        			String subject = MonexoConstant.REFERBY_VERIFY_MAIL_SUBJECT;
        			
        			sendHtmlMessage(subject, htmlBody,to);
        		} catch (MessagingException e) {
        			logger.info("Error :: {} referByVerifyMail :: {}",e.getMessage() , e);
        		}
    		};
    		Thread t = new Thread(r);
    		t.start();
        }
    
    public void sendServerDownMail(Map<String, Object> templateModel,
    		String[] to)
                throws MessagingException {
        	Runnable r = () -> {
        		try {
        			templateModel.put("gPlay", gPlay);
        			templateModel.put("iPlay", iPlay);
        			templateModel.put("monexoLogo", monexoLogo);
        			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
        			templateModel.put("callSupport", appVersino.getCallSupportNumber());
        			Context thymeleafContext = new Context();
        			thymeleafContext.setVariables(templateModel);
        			String htmlBody = templateEngine.process(MonexoConstant.SERVER_DOWN_FILE_NAME , thymeleafContext);
        			sendHtmlMessage(MonexoConstant.MAIL_SUBJECT_SERVER, htmlBody,to);
        		} catch (MessagingException e) {}
    		};
    		Thread t = new Thread(r);
    		t.start();
        }  
    
    public void sendServerDownMail(Map<String, Object> templateModel,
    		String[] to, String subject)
                throws MessagingException {
        	Runnable r = () -> {
        		try {
        			templateModel.put("gPlay", gPlay);
        			templateModel.put("iPlay", iPlay);
        			templateModel.put("monexoLogo", monexoLogo);
        			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
        			templateModel.put("callSupport", appVersino.getCallSupportNumber());
        			Context thymeleafContext = new Context();
        			thymeleafContext.setVariables(templateModel);
        			String htmlBody = templateEngine.process(MonexoConstant.SERVER_DOWN_FILE_NAME , thymeleafContext);
        			sendHtmlMessage(subject, htmlBody,to);
        		} catch (MessagingException e) {}
    		};
    		Thread t = new Thread(r);
    		t.start();
        }
    public void sendRedemptionListMail(Map<String, Object> templateModel,
    		String subject,String ...to)
                throws MessagingException {
        	Runnable r = () -> {
        		try {
        			templateModel.put("facebook", facebook);
        			templateModel.put("instagram", instagram);
        			templateModel.put("linkedin", linkedin);
        			templateModel.put("twitter", twitter);
        			templateModel.put("monexoLogo", monexoLogo);
        			Context thymeleafContext = new Context();
        			thymeleafContext.setVariables(templateModel);
        			String htmlBody = templateEngine.process(MonexoConstant.REDEMPTION_LIST_FILE , thymeleafContext);
        			sendHtmlMessage(subject, htmlBody,to);
        		} catch (MessagingException e) {}
    		};
    		Thread t = new Thread(r);
    		t.start();
        }
    public void sharePdfToUser( String subject,Map<String, Object> templateModel,String[] filePath,String ...to) throws MessagingException {
		MimeMessage message = emailSender.createMimeMessage();
		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			Context thymeleafContext = new Context();
			templateModel.put("callSupport", appVersino.getCallSupportNumber());
			templateModel.put("gPlay", gPlay);
			templateModel.put("iPlay", iPlay);
			templateModel.put("monexoLogo", monexoLogo);
			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
			thymeleafContext.setVariables(templateModel);
			String htmlBody = templateEngine.process(MonexoConstant.SHARED_PDF , thymeleafContext);
			helper.setTo(to);
			helper.setFrom(mailUserName);
			helper.setSubject(subject);
			helper.setText(htmlBody, true);
			FileSystemResource file = new FileSystemResource(filePath[0]);
			FileSystemResource file2 = new FileSystemResource(filePath[1]);
			helper.addAttachment(file.getFilename(), file);
			helper.addAttachment(file2.getFilename(), file2);
			emailSender.send(message);
		} catch (MessagingException e) {
			throw new MailParseException(e);
		}
	}
    
    
    public void sendApiLogsMail(Map<String, Object> templateModel,String ...to)
                throws MessagingException {
        		try {
        			SimpleDateFormat sdf = new SimpleDateFormat("dd/MMMM/yyyy");
        			String date = sdf.format(new Date()); 
        			templateModel.put("gPlay", gPlay);
        			templateModel.put("iPlay", iPlay);
        			templateModel.put("monexoLogo", monexoLogo);
        			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
        			templateModel.put("callSupport", appVersino.getCallSupportNumber());
        			Context thymeleafContext = new Context();
        			thymeleafContext.setVariables(templateModel);
        			String htmlBody = templateEngine.process(MonexoConstant.API_LOGS_FILE_NAME , thymeleafContext);
        			String subject = "";
        			if(profile.equalsIgnoreCase("prod")) {
        				subject = MonexoConstant.API_LOGS_REPORT_PROD_MAIL_SUBJECT + " " + date.toString();
        			}else {
        				subject = MonexoConstant.API_LOGS_REPORT_MAIL_SUBJECT + " " + date.toString();	
        			}
        			sendHtmlMessage(subject, htmlBody,to);
        		} catch (MessagingException e) {
        		}
        }
   
   public void verifyMailforRefer(Map<String, Object> templateModel,String userType,String ...to)
                throws MessagingException {
	   		logger.info("Entering verifyMailforRefer ::");
            Runnable r = () -> {
                try {
                    
                    templateModel.put("gPlay", gPlay);
                    templateModel.put("iPlay", iPlay);
                    templateModel.put("monexoLogo", monexoLogo);
                    templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
                    templateModel.put("callSupport", appVersino.getCallSupportNumber());
                    Context thymeleafContext = new Context();
                    thymeleafContext.setVariables(templateModel);
                    
                    String htmlTemp = "";
        			if(userType != null && userType.equalsIgnoreCase("p")) {
        				htmlTemp = MonexoConstant.REFER_BY_VERIFY_MAIL_FILE_NAME_PARTNER;
        			}else {
        				htmlTemp = MonexoConstant.REFER_BY_VERIFY_MAIL_FILE_NAME;
        			}
        			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
                    
                    String subject = MonexoConstant.REFERBY_VERIFY_MAIL_SUBJECT;
                    sendHtmlMessage(subject, htmlBody,to);
                    logger.info("Exit verifyMailforRefer ::");
                } catch (MessagingException e) {
                    logger.info("Error :: {} verifyMailforRefer :: {}",e.getMessage() , e);
                }
            };
            Thread t = new Thread(r);
            t.start();
        }
    
    private void sendHtmlMessage( String subject, String htmlBody,String[] filePath,String ...to) throws MessagingException {
    			logger.info("mail initiated verifyMailforRefer ::");
    				MimeMessage message = emailSender.createMimeMessage();
    				MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    				helper.setTo(to);
    				helper.setFrom(mailUserName);
    				helper.setSubject(subject);
    				helper.setText(htmlBody, true);
    				FileSystemResource file = new FileSystemResource(filePath[0]);
    				FileSystemResource file2 = new FileSystemResource(filePath[1]);
    				helper.addAttachment(file.getFilename(), file);
    				helper.addAttachment(file2.getFilename(), file2);
    				emailSender.send(message);
    			logger.info("mail sent verifyMailforRefer ::");
    }
    
    
    public void sendMail(Map<String, Object> templateModel,String userType,String ...to) throws MessagingException {
    	Runnable r = () -> {
    		try {
    			templateModel.put("gPlay", gPlay);
    			templateModel.put("iPlay", iPlay);
    			templateModel.put("monexoLogo", monexoLogo);
    			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
    			templateModel.put("callSupport", appVersino.getCallSupportNumber());
    			Context thymeleafContext = new Context();
    			thymeleafContext.setVariables(templateModel);
    			String htmlTemp = "";
    			htmlTemp = MonexoConstant.PARTNER_OTP_OR_VERIFY_MAIL_FILE_NAME;
    			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    			String subject = null;
    			subject = MonexoConstant.VERIFY_OTP_MAIL_SUBJECT;
    			logger.info("Email Subject :: {} and To :: {}",subject ,to); 
    			sendHtmlMessage(subject, htmlBody,to);
    		} catch (MessagingException e) {
    			logger.info("Error :: {} sendOtpOrVerifyMail :: {}",e.getMessage() , e);   		
    		}
		};
		Thread t = new Thread(r);
		t.start();
    }
    
    
    public void sendInvesterReportMail(String fileName,String yesDay,String report) throws MessagingException{
    	try {
    		String profileName = null;
    		logger.info("Email fileName :: {} and Date :: {}", fileName, yesDay);    		
    		Map<String, Object> templateObject = new HashMap<>();
    		templateObject.put("customerName", " " + MonexoConstant.W_USER_NAME + ",");
			templateObject.put("daily", true);
			templateObject.put("gPlay", gPlay);
			templateObject.put("iPlay", iPlay);
			templateObject.put("monexoLogo", monexoLogo);
		
    		MimeMessage message = emailSender.createMimeMessage();
    		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    		FileSystemResource file = new FileSystemResource(fileName);
    		helper.addAttachment(file.getFilename(), file);
    		helper.setFrom(mailUserName);

    		if(profile.equalsIgnoreCase("prod")) {
    			helper.setTo(new String[] {"vc@monexo.co","pandian@monexo.co","mukesh.bubna@monexo.co","amala@wylth.com","rahul@wylth.com","priya@wylth.com"});
    			profileName = MonexoConstant.PROD;
			}else {
				helper.setTo(new String[] {"techsupport@monexo.co"});
				profileName = MonexoConstant.UAT;
			}
       		
    		if(report.equals(MonexoConstant.MONTHLY)) {
    			helper.setSubject("Wylth Montly Invester Report " + profileName + " " +yesDay);
    		}else {
    			helper.setSubject("Wylth Daily Invester Report "+ profileName + " " + yesDay);	
    		}
    		
    		Context thymeleafContext = new Context();
    		thymeleafContext.setVariables(templateObject);
    	
			String htmlTemp = MonexoConstant.INVESTER_REPORT_MAIL_FILE_NAME;
			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    		helper.setText(htmlBody, true); 
    		emailSender.send(message);
    	} catch (MessagingException e) {
			logger.info("Error :: {} sendOtpOrVerifyMail :: {}",e.getMessage() , e);   		
		}
    	
    }
    
    
    public void sendSurveyReportMail(String fileName,String startDate,String endDate,String report) throws MessagingException{
    	try {
    		String profileName = null;
    		logger.info("Email fileName :: {} and Date :: {}", fileName, endDate);    		
    		Map<String, Object> templateObject = new HashMap<>();
			templateObject.put("survey", true);
			templateObject.put("endDate", endDate);
			templateObject.put("startDate", startDate);
			templateObject.put("gPlay", gPlay);
			templateObject.put("iPlay", iPlay);
			templateObject.put("monexoLogo", monexoLogo);
		
    		MimeMessage message = emailSender.createMimeMessage();
    		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    		FileSystemResource file = new FileSystemResource(fileName);
    		helper.addAttachment(file.getFilename(), file);
    		helper.setFrom(mailUserName);

    		if(profile.equalsIgnoreCase("prod")) {
    			helper.setTo(new String[] {"vc@monexo.co","pandian@monexo.co","mukesh.bubna@monexo.co","amala@wylth.com","rahul@wylth.com","priya@wylth.com"});
    			profileName = MonexoConstant.PROD;
			}else {
				helper.setTo(new String[] {"techsupport@monexo.co"});
				profileName = MonexoConstant.UAT;
			}
       		
    		if(report.equals(MonexoConstant.INVESTOR_SURVEY)) {
    			helper.setSubject("Investor Survey Report " + profileName + " " +endDate);
    		}else {
    			helper.setSubject("Partner Survey Report "+ profileName + " " + endDate);	
    		}
    		
    		Context thymeleafContext = new Context();
    		thymeleafContext.setVariables(templateObject);
    	
			String htmlTemp = MonexoConstant.SURVEY_REPORT_FILE_NAME;
			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    		helper.setText(htmlBody, true); 
    		emailSender.send(message);
    	} catch (MessagingException e) {
			logger.info("Error :: {} SurveyRepo :: {}",e.getMessage() , e);   		
		}
    	
    }
    
    public void sendQuizReportMail(String fileName,String startDate,String endDate,String report) throws MessagingException{
    	try {
    		String profileName = null;
    		logger.info("Email fileName :: {} and Date :: {}", fileName, endDate);    		
    		Map<String, Object> templateObject = new HashMap<>();
			templateObject.put("quiz", true);
			templateObject.put("startDate", startDate);
			templateObject.put("endDate", endDate);
			templateObject.put("gPlay", gPlay);
			templateObject.put("iPlay", iPlay);
			templateObject.put("monexoLogo", monexoLogo);
		
    		MimeMessage message = emailSender.createMimeMessage();
    		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    		FileSystemResource file = new FileSystemResource(fileName);
    		helper.addAttachment(file.getFilename(), file);
    		helper.setFrom(mailUserName);

    		if(profile.equalsIgnoreCase("prod")) {
    			helper.setTo(new String[] {"vc@monexo.co","pandian@monexo.co","mukesh.bubna@monexo.co"});
    			profileName = MonexoConstant.PROD;
			}else {
				helper.setTo(new String[] {"techsupport@monexo.co"});
				profileName = MonexoConstant.UAT;
			}
       		
    		if(report.equals(MonexoConstant.INVESTOR_QUIZ)) {
    			helper.setSubject("Investor Quiz Report " + profileName + " " +endDate);
    		}else {
    			helper.setSubject("Partner Quiz Report "+ profileName + " " + endDate);	
    		}
    		
    		Context thymeleafContext = new Context();
    		thymeleafContext.setVariables(templateObject);
    	
			String htmlTemp = MonexoConstant.SURVEY_REPORT_FILE_NAME;
			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    		helper.setText(htmlBody, true); 
    		emailSender.send(message);
    	} catch (MessagingException e) {
			logger.info("Error :: {} SurveyRepo :: {}",e.getMessage() , e);   		
		}
    	
    }
    
    public void sendPaymentLinkResponse(Map<String, Object> templateModel,String orderStatus,String ...to) throws MessagingException {
    	Runnable r = () -> {
    		try {
    			templateModel.put("gPlay", gPlay);
    			templateModel.put("iPlay", iPlay);
    			templateModel.put("monexoLogo", monexoLogo);
    			templateModel.put("monexoPartnerLogo", monexoPartnerLogo);
    			templateModel.put("callSupport", appVersino.getCallSupportNumber());
    			Context thymeleafContext = new Context();
    			thymeleafContext.setVariables(templateModel);
    			String htmlTemp = "";
    			htmlTemp = MonexoConstant.PAYMENT_LINK_RESPONSE_FILE_NAME;
    			
    			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    			
    			String subject = null;
    			if(orderStatus.equals("SUCCESS"))
    				subject = MonexoConstant.PAYMENT_LINK_SUCCESSFUL_SUBJECT;
    			else
    				subject = MonexoConstant.PAYMENT_LINK_FAILED_SUBJECT;
    			
    			logger.info("Email Subject :: {} and To :: {}",subject ,to); 
    			sendHtmlMessage(subject, htmlBody,to);
    		} catch (MessagingException e) {
    			logger.info("Error :: {} sendPaymentLinkResponse :: {}",e.getMessage() , e);   		
    		}
		};
		Thread t = new Thread(r);
		t.start();
    }
    public void sendPanVerifyReportMail(String fileName,String yesDay, boolean isPanverified, String ...to) throws MessagingException{
    	try {
    		String profileName = null;
    		logger.info("Email fileName :: {} and Date :: {}", fileName, yesDay);    		
    		Map<String, Object> templateObject = new HashMap<>();
    		templateObject.put("customerName", " " + "Team" + ",");
			templateObject.put("gPlay", gPlay);
			templateObject.put("iPlay", iPlay);
			templateObject.put("monexoLogo", monexoLogo);
		
    		MimeMessage message = emailSender.createMimeMessage();
    		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    		FileSystemResource file = new FileSystemResource(fileName);
    		helper.addAttachment(file.getFilename(), file);
    		helper.setFrom(mailUserName);
    		helper.setTo(to);
    		if(profile.equalsIgnoreCase("prod")) {
    			profileName = MonexoConstant.PROD;
			}else {
				profileName = MonexoConstant.UAT;
			}
    		if(isPanverified) {
    			templateObject.put("panverified", true);
    			helper.setSubject("Pan Verified Customer Report " + profileName + " " +yesDay);
    		}else {
    			templateObject.put("multipleSip", true);
    			helper.setSubject("Sip Presentation Report " + profileName + " " +yesDay);
    		}
    		Context thymeleafContext = new Context();
    		thymeleafContext.setVariables(templateObject);
    	
			String htmlTemp = MonexoConstant.INVESTER_REPORT_MAIL_FILE_NAME;
			String htmlBody = templateEngine.process(htmlTemp , thymeleafContext);
    		helper.setText(htmlBody, true); 
    		emailSender.send(message);
    	} catch (MessagingException e) {
			logger.info("Error :: {} sendOtpOrVerifyMail :: {}",e.getMessage() , e);   		
		}
    	
    }

	 public void sendPreDebtMail(Map<String, Object> templateObject,
	    		String subject,String ...to)
	                throws MessagingException {
	        	Runnable r = () -> {
	        		try {
	        			templateObject.put("gPlay", gPlay);
	        			templateObject.put("iPlay", iPlay);
	        			templateObject.put("monexoLogo", monexoLogo);
	        			Context thymeleafContext = new Context();
	        			thymeleafContext.setVariables(templateObject);
	        			String htmlBody = templateEngine.process(MonexoConstant.PREDEBT_FILENAME , thymeleafContext);
	        			sendHtmlMessage(subject, htmlBody,to);
	        		} catch (MessagingException e) {}
	    		};
	    		Thread t = new Thread(r);
	    		t.start();
	        }
	 
	 public void sendSipStatusMail(Map<String, Object> templateObject,
	    		String subject,String ...to)
	                throws MessagingException {
	        	Runnable r = () -> {
	        		try {
	        			templateObject.put("gPlay", gPlay);
	        			templateObject.put("iPlay", iPlay);
	        			templateObject.put("monexoLogo", monexoLogo);
	        			Context thymeleafContext = new Context();
	        			thymeleafContext.setVariables(templateObject);
	        			String htmlBody = templateEngine.process(MonexoConstant.SIPSTS_FILENAME, thymeleafContext);
	        			sendHtmlMessage(subject, htmlBody,to);
	        		} catch (MessagingException e) {}
	    		};
	    		Thread t = new Thread(r);
	    		t.start();
	        }
    
}
