package com.monexo.serviceimpl;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import javax.mail.MessagingException;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.itextpdf.text.DocumentException;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.AadharVerificationDetails;
import com.monexo.entity.DAOUser;
import com.monexo.entity.OfficeAddress;
import com.monexo.entity.PanDetails;
import com.monexo.entity.QuizData;
import com.monexo.entity.QuizResponseEntity;
import com.monexo.entity.ResidenceAddress;
import com.monexo.entity.SurveyData;
import com.monexo.entity.SurveyResponseEntity;
import com.monexo.entity.UserDetails;
import com.monexo.entity.VideoDataEntity;
import com.monexo.jwt.JwtResponse;
import com.monexo.proxy.SFClient;
import com.monexo.proxy.SFTokenClient;
import com.monexo.repository.OfficeAddressRepository;
import com.monexo.repository.PanRepository;
import com.monexo.repository.QuizDataRepository;
import com.monexo.repository.QuizResponseRepository;
import com.monexo.repository.ResidenceAddressRepository;
import com.monexo.repository.ScreenStateRepository;
import com.monexo.repository.SurveyDataRepository;
import com.monexo.repository.SurveyResponseRepository;
import com.monexo.repository.UserDao;
import com.monexo.repository.UserDetailRepository;
import com.monexo.repository.VideoDataRepository;
import com.monexo.request.CustomerIdRequest;
import com.monexo.request.DeleteUserAPIRequest;
import com.monexo.request.MipRequest;
import com.monexo.request.SFCustomerIdAPIRequest;
import com.monexo.request.SegmentRequest;
import com.monexo.request.WebHookPayloadLotasPay;
import com.monexo.response.CustomerIdResponse;
import com.monexo.response.QuizDataDTO;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SFCustomerIdAPIResponse;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.SalesForceTokenResponse;
import com.monexo.response.SurveyDataDTO;
import com.monexo.service.CustomerIdService;
import com.monexo.service.SegmentTriggerService;
import com.utility.Constants;
import com.utility.HeaderComponent;

import feign.Response;
import feign.gson.GsonDecoder;

@Service
public class CustomerIdServiceImpl implements CustomerIdService {

	private static final Logger logger = LogManager.getLogger(CustomerIdServiceImpl.class);
//	@Value("${salesforce.token.username}")
//	private String userName;
//
//	@Value("${salesforce.token.password}")
//	private String password;
//
//	@Value("${salesforce.token.grant_type}")
//	private String grant_type;
//
//	@Value("${salesforce.token.client_id}")
//	private String client_id;

//	@Value("${salesforce.token.client_secret}")
//	private String client_secret;
	@Value("${verify-email-url}")
	private String verifyEmailUrl;

	@Autowired
	private SFTokenClient sfTokenClient;
	@Autowired
	private PdfEditingService pdfEditingService;

	@Autowired
	private SFClient sfClient;

	@Autowired
	private PanRepository panRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private ScreenStateRepository screenStateRepository;

	@Autowired
	private JwtUserDetailsService jwtUserDetailsService;

	@Autowired
	private PasswordEncoder bcryptEncoder;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired
	private UserDao jwtUserRepo;
	
	@Autowired
	private SegmentTriggerService segmentTriggerService;
	
	@Autowired
	private OfficeAddressRepository officeAddressRepository;
	
	@Autowired
	private ResidenceAddressRepository residenceAddressRepository;

	@Autowired 
	CommonService commonService;
	
	@Autowired
	HeaderComponent headerComponent;
	
	@Autowired
	RestTemplate restTemplate;
	
	@Value("${spring.profiles.active}")
	private String profile;
	
	@Autowired
	private SurveyDataRepository surveyDataRepository;
	
	@Autowired
	private QuizDataRepository quizDataRepository;
	
	@Autowired
	private VideoDataRepository videoDataRepository;
	
	@Autowired
	private SurveyResponseRepository surveyResponseRepository;
	
	@Autowired
	private QuizResponseRepository quizResponseRepository;

	@Autowired
	private MipServiceImpl mipServiceImpl;
	
	public String getSalesForceToken() {
//		SalesForceTokenResponse sfToken = this.sfTokenClient.getSFToken(userName, password, grant_type, client_id,
//				client_secret);
		return commonService.getSalesfToken();
	}

	@SuppressWarnings("unused")
	public ResponsePacket<Object> verifyOtp(CustomerIdRequest cidRequest) {

		/* TODO Validate cidRequest all field */
		try {
			logger.info("Request Packet ::::: "+cidRequest);
			String otp = cidRequest.getOtp();
			String pan = cidRequest.getPan();
			PanDetails panDetails = this.panRepository.getPanDetailsByPanNumber(pan);
			if (null == panDetails) {
				return new ResponsePacket<Object>(null, "400", MonexoConstant.INVALID_PAN_ENTER);
			}
			/*
			 * if(userDetailRepository.getUserDetailsByEmail(cidRequest.getEmail()) !=null)
			 * return new ResponsePacket<Object>(null, "400",
			 * MonexoConstant.EMAIL_ID_EXIST);
			 */
			/* OTP Check */
			Date currentDate  = new Date();
			Date expireDate = panDetails.getExpireAt();
			if (currentDate.compareTo(expireDate) > 0) {
			    logger.info("Signup Time  ::: Otp Expired:::  Current Date ="+currentDate+"    ExpireDate="+expireDate);
			    return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("400"),MonexoConstant.OTP_EXPIRED);
			} 
			
			String dbOtp = panDetails.getOtp();

			if(cidRequest.getReferBy() == null) {
				if (null == dbOtp || !dbOtp.equalsIgnoreCase(otp)) {
					return new ResponsePacket<Object>(null, "400", MonexoConstant.INVALID_OTP_ENTER);
				}
			}	

			String firstName = null;
			String lname = null;
			String fullName = null;
			String middle_name = null;
			String cid = null;
//		PanDetails panDetails = null;
			SFCustomerIdAPIResponse sfCustomerIdResponse = null;
			String sftoken = getSalesForceToken();

			if (panDetails != null) {
				logger.info("Pan Request :::: "+panDetails);
				firstName = panDetails.getFirstName();
				lname = panDetails.getLastName();
				fullName = panDetails.getFullName();
				middle_name = panDetails.getMiddleName();

				/*
				 * if (!TextUtils.isEmpty(fullName) && fullName.contains(" ")) { boolean
				 * lnameNull = false; if (TextUtils.isEmpty(lname)) { lname = ""; lnameNull =
				 * true; } String[] name = fullName.split(" "); if (name.length > 1) { for (int
				 * i = 0; i < name.length; i++) { if (i == 0 && TextUtils.isEmpty(fName)) {
				 * fName = name[i]; } else if (lnameNull) { lname = lname + " " + name[i]; } } }
				 * 
				 * } else if (fullName != null) { if (fName == null) fName = fullName; if (lname
				 * == null) lname = fullName; }
				 */
				UserDetails userDe = userDetailRepository.getUserByPanAndMobile(pan, cidRequest.getPhone());
				

				if (userDe != null) {
					logger.info("if user Details not ");
					return new ResponsePacket<Object>(null, "400", MonexoConstant.USER_ALREADY_EXIST_TRY_LOGIN);
				}

			} else {
				logger.info("if user Details null ");
				return new ResponsePacket<Object>(null, "400",
						MonexoConstant.INVALID_PAN_ENTER);
			}

			SFCustomerIdAPIRequest sfcidRequest = new SFCustomerIdAPIRequest();
			sfcidRequest.setEmail(cidRequest.getEmail());
			sfcidRequest.setFirstName(firstName);
			sfcidRequest.setLastName(lname.trim());
			sfcidRequest.setName(fullName);
			sfcidRequest.setMiddleName(middle_name);
			
			sfcidRequest.setPanNumber(cidRequest.getPan());
			sfcidRequest.setPhone(cidRequest.getPhone());
			sfcidRequest.setGender(panDetails.getGender());
			//Get terms and conditions html file and read convert into string
//			if(profile.equalsIgnoreCase("prod")) {
//			Resource resource = new ClassPathResource("mail-templates/t_and_c.html");
//		    FileInputStream file = new FileInputStream(resource.getFile());
//		    String htmlTAndC = new String(file.readAllBytes(), StandardCharsets.UTF_8);
//			sfcidRequest.setTc(htmlTAndC);
//			}
			sfcidRequest.setTc(MonexoConstant.T_C_LINK);
			sfcidRequest.setFlatNo(panDetails.getBuildingName());
			if (panDetails.getStreetName() == null && panDetails.getLocality() == null){
				sfcidRequest.setDoorNo(null);
			}else if(panDetails.getLocality() != null && panDetails.getStreetName() == null){
				sfcidRequest.setDoorNo(panDetails.getLocality());
			}else{
				sfcidRequest.setDoorNo(panDetails.getStreetName()+" "+panDetails.getLocality());
			}
			sfcidRequest.setPincode(panDetails.getPinCode());
			sfcidRequest.setCity(panDetails.getCity());
			sfcidRequest.setState(panDetails.getState());
			sfcidRequest.setAadharNumber(cidRequest.getAadharNumber());
			sfcidRequest.setIp(cidRequest.getIp());
			sfcidRequest.setUser_type(cidRequest.getUserType());
			sfcidRequest.setReferBy(cidRequest.getReferBy());
			
			
			try {
				SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
				Date startdate= format1.parse(panDetails.getDob());
				Period age = Period.between(convertToLocalDate(startdate), convertToLocalDate(new Date()));
				sfcidRequest.setAge(age.getYears());
				sfcidRequest.setDob(panDetails.getDob());
			} catch (ParseException e1) {
				logger.info("error to get AGE  "+e1);
			}

			logger.info("Salesforce request packet for CID ::: "+ sfcidRequest);
			Response sfCustomerId = this.sfClient.getSFCustomerId("Bearer " + sftoken, sfcidRequest);
			GsonDecoder gsonDecoder = new GsonDecoder();

			sfCustomerIdResponse = (SFCustomerIdAPIResponse) gsonDecoder.decode(sfCustomerId,
					SFCustomerIdAPIResponse.class);
			CustomerIdResponse cidResponse = new CustomerIdResponse();
			if (null != sfCustomerIdResponse && null != sfCustomerIdResponse.getCustomerId()) {
				cid = sfCustomerIdResponse.getCustomerId();
				
				
				if(TextUtils.isEmpty(panDetails.getGender())){ 

					OfficeAddress officeAddress= new OfficeAddress();
					
					
					logger.info("This Address details is Organization related  ::::");
					
					officeAddress.setCustomerId(cid);
					officeAddress.setFlatNo(sfcidRequest.getFlatNo());
					
					officeAddress.setDoorNo(sfcidRequest.getDoorNo());
					
					officeAddress.setPincode(sfcidRequest.getPincode());
					officeAddress.setCity(sfcidRequest.getCity());
					officeAddress.setState(sfcidRequest.getState());
					
					officeAddressRepository.save(officeAddress);
					
					logger.info("Office Address saved ::::"+officeAddress);
					
				}
				
				else {
					
					logger.info("This Address details is Person related ::::");
					
					ResidenceAddress residenceAddress = new ResidenceAddress();
					
					residenceAddress.setCustomerId(cid);
					
					residenceAddress.setFlatNo(sfcidRequest.getFlatNo());
					
					residenceAddress.setDoorNo(sfcidRequest.getDoorNo());
					residenceAddress.setPincode(sfcidRequest.getPincode());
					residenceAddress.setCity(sfcidRequest.getCity());
					residenceAddress.setState(sfcidRequest.getState());
					
					residenceAddressRepository.save(residenceAddress);
					
					logger.info("Residence Address saved ::::"+residenceAddress);
					
					
				}
				if (userDetailRepository.findByCustomerId(cid) != null) {
					return new ResponsePacket<Object>(null, "500", MonexoConstant.USER_ALREADY_EXIST_TRY_LOGIN);
				}

				cidResponse.setCustomerId(cid);
				UserDetails userDetails = new UserDetails();
				userDetails.setCustomerId(cid);
				userDetails.setEmail(cidRequest.getEmail());
				userDetails.setFullName(fullName);
				userDetails.setPanDetails(panDetails);
				userDetails.setPhoneNumber(cidRequest.getPhone());
				userDetails.setScreenState(screenStateRepository.findByState(Constants.state_2));
				/* User Register with jwt */
				DAOUser newUser = jwtUserRepo.findByUsername(cidRequest.getPhone());
				if(newUser == null) {
					UUID uuid = UUID.randomUUID();
					newUser = new DAOUser();
					String recordId = uuid.toString();
					newUser.setRecordId(recordId);
					newUser.setPassword(bcryptEncoder.encode(recordId));
					newUser.setTokenClear(false);
					newUser.setUsername(cidRequest.getPhone());
				}
				userDetails.setJwtUser(newUser);
				userDetails.setAadharNumber(cidRequest.getAadharNumber());
				userDetails.setUserType(cidRequest.getUserType());
				userDetails.setReferBy(cidRequest.getReferBy());
				userDetails.setInvestor(true);
				userDetails.setEmployee(false);
				if(cidRequest.getReferBy() == null) {
					userDetails.setFirstTimeLogin(false);
				}else {
					userDetails.setFirstTimeLogin(true);
				}
				if(cidRequest.getUserType()!= null && cidRequest.getUserType().equalsIgnoreCase("p")) {
					userDetails.setPartner(true);
				}else {
					userDetails.setPartner(false);
				}
				this.userDetailRepository.save(userDetails);
				//to update customer register event in pan_details table
				panDetails.setIsRegistered(true);
				this.panRepository.save(panDetails);

				logger.info("User Details :::::: "+userDetails);
				JwtResponse jwtResponse = jwtUserDetailsService.authentication(cidRequest.getPhone(), newUser.getRecordId());
				cidResponse.setJwtResponse(jwtResponse);
				
				/* Verify Otp */
				Map<String, Object> templateObject = new HashMap<>();
				String userName = userDetails.getFullName();
				if(userName == null)
					userName = "User";
				templateObject.put("customerName", " "+userName+",");
				templateObject.put("otpVerify", true);
				templateObject.put("verifyLink", verifyEmailUrl+cid);
				templateObject.put("subject", "verify");
				if(cidRequest.getReferBy() == null) {
					try {
						emailServiceImpl.sendOtpOrVerifyMail(templateObject,cidRequest.getUserType(),userDetails.getEmail());
					} catch (MessagingException e) {
						logger.info("Error :: {} SignupVerify---->OtpOrVerifyMail Email Error :: {}", e.getMessage(),e);
					}	
				}
				if(cidRequest.getReferBy() == null) {
					
					String userType;
				
					if(cidRequest.getUserType() != null) {
						userType = "P";
					}else {
						userType = "I";
					}
					/* Share Pdf to users */
					try {
						pdfEditingService.sharePdfToUser(userType, cid, fullName, userDetails.getEmail(), userDetails.getPhoneNumber(), userDetails.getCreateDate().toString(), sfcidRequest.getIp(), userDetails.getCreateDate().toString(), pan);
						logger.info("---------------PDF Shared Successfully-----------------");
					} catch (DocumentException | MessagingException e) {
						logger.info("Error :: {} SignupVerify---->sharePdfToUser Email Error :: {}", e.getMessage(),e);
					}
			  }
				
			}
			
			try {
				SegmentRequest segmentRequest = new SegmentRequest();
				segmentRequest.setSegment_key("Lender-Not-Funded");
				segmentRequest.setSegment_title("Lender-Not-Funded");
				logger.info("Event Trigger for Add Segment: {}",segmentRequest.getSegment_key());
				segmentTriggerService.segmentTrigger(segmentRequest, cidResponse.getCustomerId());
				
				}
				catch (Exception e) {
					logger.error("Error for Event trigger for Add Segment " + e.getMessage(), e);
				}
			MipRequest mipRequest = new MipRequest();
			mipRequest.setCustomerId(cid);
			mipRequest.setMipOptionId(4);
			try {
				mipServiceImpl.saveMipDetails(mipRequest);
			} catch (Exception e) {
				e.printStackTrace();
			}
			logger.info("cidResponse :::: {}",cidResponse);
			logger.info("sfCustomerIdResponse :::: {} ",sfCustomerIdResponse);
			return new ResponsePacket<Object>(cidResponse, sfCustomerIdResponse.getStatusCode(),
					sfCustomerIdResponse.getStatusMessage());
		} catch (IOException e) {
			logger.error("Error :::: {} SignUp verifyOtp Error :: {}",e.getLocalizedMessage(),e);
			return new ResponsePacket<Object>(null, "500", e.getMessage());
		}

	}
	private LocalDate convertToLocalDate(Date input) {
		LocalDate date = input.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		return date;
	}

	
	
	@Override
	public ResponsePacket<Object> referByMail(CustomerIdRequest cidRequest) {
		
		UserDetails customerDetails = userDetailRepository.findByCustomerId(cidRequest.getCustomerId());
		UserDetails refCustomerDetails = userDetailRepository.findByCustomerId(cidRequest.getReferBy());
		String userType = "i";
		
		Map<String, Object> templateObject = new HashMap<>();
        String userName = customerDetails.getFullName();
        String partnerName = refCustomerDetails.getFullName();
        if(userName == null)
            userName = "User";
        templateObject.put("customerName", " "+userName+",");
        templateObject.put("partnerName", " "+partnerName+",");
        templateObject.put("otpVerify", true);
        templateObject.put("verifyLink", verifyEmailUrl + customerDetails.getCustomerId());
        templateObject.put("subject", "verify");
        try {
            emailServiceImpl.sendOtpOrVerifyMail(templateObject,userType,customerDetails.getEmail());
        } catch (MessagingException e) {
            logger.info("Error :: {} SignupVerify---->OtpOrVerifyMail Email Error :: {}", e.getMessage(),e);
            return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
    				MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
        }

        /* Refer By Verify Mail */
        if(cidRequest.getReferBy() != null ) {
//        	UserDetails refCustomerDetails = userDetailRepository.findByCustomerId(cidRequest.getReferBy());
            Map<String, Object> templateReferByVerify = new HashMap<>();
            templateReferByVerify.put("customerName", " "+userName+",");
            if(refCustomerDetails!=null) {
            	templateReferByVerify.put("partnerName", " "+refCustomerDetails.getFullName()+",");
            }
            
            try {
  
                emailServiceImpl.verifyMailforRefer(templateReferByVerify, customerDetails.getEmail());
              
            } catch (MessagingException e) {
                logger.info("Error :: {} SignupVerify----> Partner refer BY User Email Error :: {}", e.getMessage(),e);
                return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
        				MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
            }
        }
		
		
        return new ResponsePacket<>(null, MonexoConstant.statusCode.get("200"),
				MonexoConstant.MAIL_SENT_SUCCESSFULLY);
				
	}
	
	@Override
	public ResponsePacket<Object> deleteUserOnUat(DeleteUserAPIRequest cidRequest) {
		
		if(profile.equalsIgnoreCase("uat")) {
		
		if(cidRequest.getPanNumber() == null) {
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
    				MonexoConstant.INVALID_PAN_ENTER);
		}
		
		UserDetails userDetails = userDetailRepository.findByPanId(cidRequest.getPanNumber());
		if(userDetails == null) {
			logger.info("This pan is not exsit on Java side {}",cidRequest.getPanNumber());
		}else {
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");  
			LocalDateTime now = LocalDateTime.now();  
			userDetails.setPhoneNumber(dtf.format(now));
			PanDetails pan = panRepository.getPanDetailsByPan("DUMMYPAN1");
			if(pan!=null) {
				userDetails.setPanDetails(pan);	
			}
			
		}
		try {
			cidRequest.setDeleteVia("pan");
			logger.info("User Delete on UAT request package {}", cidRequest);
			HttpEntity<DeleteUserAPIRequest> entity = new HttpEntity<DeleteUserAPIRequest>(
					cidRequest, headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(MonexoConstant.USER_DELETE_URL_UAT, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			
			logger.info("User Delete on UAT response from Salesforce {}", response);
			
			userDetailRepository.save(userDetails);
			
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("200"),
					MonexoConstant.USER_DELETED);
			
		}catch (Exception e) {
			logger.info("Error :: {} Delete user----> Error :: {}", e.getMessage(),e);
            return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
    				MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
		}
		
	}else {
		logger.info("You are not in UAT environment pan Delete {}",cidRequest.getPanNumber());
        return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
				MonexoConstant.USER_DELETED_ON_UAT_MESSAGE);
	}
  }
	
	@Override
	public ResponsePacket<Object> getVideosData(String userType) {
		logger.info("CustomerIdServiceImpl --> getVideosData started");
		try {
			if(userType != null && userType.equalsIgnoreCase("p")){
				userType = "P";
			}else {
				userType = "I";
			}
			List<VideoDataEntity> videoData = videoDataRepository.getVideoByUserType(userType);
			logger.info("getVideosData data {}", videoData);
			 return new ResponsePacket<>(videoData, MonexoConstant.statusCode.get("200"),
						MonexoConstant.SUCCESS);
		}catch (Exception e) {
			logger.info("CustomerIdServiceImpl --> getVideosData ErrorMessage :: {}  Error :: {}", e.getMessage(),e);
		}
		
		 return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
		
	}
	
	@Override
	public ResponsePacket<Object> getSurveyData(String userType,String customer_id) {
		logger.info("CustomerIdServiceImpl --> getSurveyData started");
		try {
			if(userType != null && userType.equalsIgnoreCase("p")){
				userType = "P";
			}else {
				userType = "I";
			}
			LocalDate tdyDate = LocalDate.now();
			DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
			
			List<SurveyData> surveyDataList = surveyDataRepository.getSurveyDatabyUserType(userType);
			logger.info("getSurveyData data {}", surveyDataList);
			List<SurveyData> surveyDataList1 =new ArrayList<SurveyData>();

			for(SurveyData sdl:surveyDataList) {
				LocalDate startDate=LocalDate.parse(sdl.getStart_date(), dtf);
				LocalDate endDate=LocalDate.parse(sdl.getEnd_date(), dtf);
				if(!(tdyDate.isBefore(startDate)) && !(tdyDate.isAfter(endDate)))  {
					surveyDataList1.add(sdl);
				}
			}
			logger.info("surveyDataList1  value {}:::::", surveyDataList1);
			if(!surveyDataList1.isEmpty()) {

				SurveyDataDTO surveyDTO=new SurveyDataDTO();
				for(SurveyData surveyData : surveyDataList1) {
					surveyDTO.setEnd_date(surveyData.getEnd_date());
					surveyDTO.setQuestion(surveyData.getQuestion());
					surveyDTO.setSurveyId(surveyData.getSurveyId());
					surveyDTO.setSurveyImg(surveyData.getSurveyImg());
					surveyDTO.setStart_date(surveyData.getStart_date());
					surveyDTO.setUserType(surveyData.getUserType());
	
					List<String> option=new ArrayList<String>();
					option.add(surveyData.getOption_1());
					option.add(surveyData.getOption_2());
					option.add(surveyData.getOption_3());
					option.add(surveyData.getOption_4());
	
					surveyDTO.setOption(option);
				}
				logger.info("surveyDTO value{} :::::", surveyDTO);
				List<SurveyResponseEntity> surveyResponse=this.surveyResponseRepository.getSurveyAnswered(customer_id,userType);
			
			
				if(!surveyResponse.isEmpty()) {
					return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
							MonexoConstant.SURVEY_ANSWERED);
				}
				 return new ResponsePacket<>(surveyDTO, MonexoConstant.statusCode.get("200"),
							MonexoConstant.SUCCESS);
			}else {
				return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
						MonexoConstant.NO_SURVEY_AVAILABLE);
			}
		}catch (Exception e) {
			logger.info("CustomerIdServiceImpl --> getSurveyData ErrorMessage :: {}  Error :: {}", e.getMessage(),e);
		}
		
		 return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
		
	}
	@Override
	public ResponsePacket<Object> getQuizData(String userType,String customer_id) {
		logger.info("CustomerIdServiceImpl --> getQuizData started");
		try {
			if(userType != null && userType.equalsIgnoreCase("p")){
				userType = "P";
			}else {
				userType = "I";
			}
			LocalDate tdyDate = LocalDate.now();
			DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
			List<QuizData> quizDataList =quizDataRepository.getQuizDatabyUserType(userType);
			logger.info("getQuizData data {}", quizDataList);
			List<QuizData> quizDataList1 =new ArrayList<QuizData>();
			
			for(QuizData qdl:quizDataList) {
				LocalDate startDate=LocalDate.parse(qdl.getStart_date(), dtf);
				LocalDate endDate=LocalDate.parse(qdl.getEnd_date(), dtf);
				if(!(tdyDate.isBefore(startDate))&& !(tdyDate.isAfter(endDate)))  {
					quizDataList1.add(qdl);
				}
			}
			logger.info("quizDataList1  value {}:::::", quizDataList1);
			if(!quizDataList1.isEmpty()) {
				QuizDataDTO quizDTO=new QuizDataDTO();
				for(QuizData quizData:quizDataList1) {
					quizDTO.setAnswers(quizData.getAnswers());
					quizDTO.setEnd_date(quizData.getEnd_date());
					quizDTO.setQuestion(quizData.getQuestion());
					quizDTO.setQuizId(quizData.getQuizId());
					quizDTO.setQuizImage(quizData.getQuizImage());
					quizDTO.setStart_date(quizData.getStart_date());
					quizDTO.setUserType(quizData.getUserType());
	
					List<String> option=new ArrayList<String>();
					option.add(quizData.getOption_1());
					option.add(quizData.getOption_2());
					
					quizDTO.setOption(option);
				}
				logger.info("quizDTO value{} :::::", quizDTO);
				List<QuizResponseEntity> quizresponse=this.quizResponseRepository.getQuizAnswered(customer_id, userType);
			
				if(!quizresponse.isEmpty()) {
					return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
							MonexoConstant.QUIZ_ANSWERED);
				}
				 return new ResponsePacket<>(quizDTO, MonexoConstant.statusCode.get("200"),
							MonexoConstant.SUCCESS);
			}else {
				return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
						MonexoConstant.NO_QUIZ_AVAILABLE);
			}
		}catch (Exception e) {
			logger.info("CustomerIdServiceImpl --> getQuizData ErrorMessage :: {}  Error :: {}", e.getMessage(),e);
		}
		
		 return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);	
	}
}
