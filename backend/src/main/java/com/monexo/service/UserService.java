package com.monexo.service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.thymeleaf.spring5.SpringTemplateEngine;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.dto.Lsr;
import com.monexo.dto.MonthlyInvesterUserDetails;
import com.monexo.entity.DAOUser;
import com.monexo.entity.Deeplink;
import com.monexo.entity.FlyEventSfEntity;
import com.monexo.entity.LocationData;
import com.monexo.entity.Login;
import com.monexo.entity.NomineeDetails;
import com.monexo.entity.PanDetails;
import com.monexo.entity.PortfolioStatus;
import com.monexo.entity.QuizResponseEntity;
import com.monexo.entity.ScreenState;
import com.monexo.entity.StatusTable;
import com.monexo.entity.SurveyResponseEntity;
import com.monexo.entity.UserDetails;
import com.monexo.jwt.JwtResponse;
import com.monexo.marketplace.response.UserTokenResponse;
import com.monexo.proxy.NetCoreSMSClient;
import com.monexo.repository.AadharVerificationRepository;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.DeeplinkRepository;
import com.monexo.repository.FlyEventSfRepository;
import com.monexo.repository.LocationRepository;
import com.monexo.repository.LoginRepository;
import com.monexo.repository.MipRepository;
import com.monexo.repository.NomineeDeatailsRepository;
import com.monexo.repository.OfficeAddressRepository;
import com.monexo.repository.PanRepository;
import com.monexo.repository.PortfolioStatusRepository;
import com.monexo.repository.QuizResponseRepository;
import com.monexo.repository.ResidenceAddressRepository;
import com.monexo.repository.StatusTableRepository;
import com.monexo.repository.SurveyResponseRepository;
import com.monexo.repository.UserDao;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AgentCoderequest;
import com.monexo.request.AppsFlyRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.request.FlyyUserTokenRequest;
import com.monexo.request.LocationRequest;
import com.monexo.request.LoginRequest;
import com.monexo.request.Monsiptran;
import com.monexo.request.OsUpdateRequest;
import com.monexo.request.SalesforceEventRequest;
import com.monexo.request.SfTestReq;
import com.monexo.request.SignUpRequest;
import com.monexo.request.UpdateRequest;
import com.monexo.request.UserTypeUpdateRequest;
import com.monexo.request.VerifyLoginOTPRequest;
import com.monexo.response.BankAccountDetailsResponse;
import com.monexo.response.NominatimAddress;
import com.monexo.response.NominatimResponse;
import com.monexo.response.OfficeAddressResponse;
import com.monexo.response.ResidenceAddressResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.UserDetailsResponse;
import com.monexo.serviceimpl.EmailServiceImpl;
import com.monexo.serviceimpl.JwtUserDetailsService;
import com.monexo.serviceimpl.PdfEditingService;
import com.utility.ApplicationUtils;

@Service
public class UserService {

	@Autowired
	private NetCoreSMSClient client;

	@Autowired
	private PanRepository panRepository;
	
	@Autowired
	private LocationRepository locationRepository;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired 
	private DeeplinkRepository deeplinkRepository;
	/*
	 * @Autowired private SignUpRepository signUpRepository;
	 */

	@Autowired
	private LoginRepository loginRepository;
	@Autowired
	private EmailServiceImpl emailServiceImpl;

	@Autowired
	AadharVerificationRepository aadharVerificationRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private NomineeDeatailsRepository nomineeDeatailsRepository;

	@Autowired
	private BankDetailsSaveRepository bankDetailsSaveRepository;

	@Autowired
	private MipRepository mipRepository;

	@Autowired
	private OfficeAddressRepository officeAddressRepository;

	@Autowired
	private ResidenceAddressRepository residenceAddressRepository;
	
	@Autowired
	private SurveyResponseRepository surveyResponseRepository; 
	
	@Autowired
	private QuizResponseRepository quizResponseRepository;

	@Autowired
	private UserDao userDaoJwtRepo;

	@Autowired
	private JwtUserDetailsService jwtUserDetailsService;

	@Autowired
	private PasswordEncoder bcryptEncoder;

	@Autowired
	private UserDao jwtUserRepo;

	@Autowired
	private SalesforceService salesforceService;

	@Value("${netcore.sms.feedid}")
	private String feedid;

	@Value("${netcore.sms.username}")
	private String username;

	@Value("${netcore.sms.password}")
	private String password;

	@Value("${netcore.sms.senderid}")
	private String senderid;
	
	@Value("${nominatim.reverseGeoCoding-url}")
	private String reverseGeoCoding;
	
	@Autowired
	private PdfEditingService pdfEditingService;
	
	@Autowired
	private FlyEventSfRepository flyEventSfRepository;

	@Autowired
	FlyyTriggerService flyyTriggerService;
	
	@Value("${t-c.daily-rep-path}")
	private String dailyRepPath;
	
	@Value("${t-c.survey-rep-path}")
	private String surveyRepPath;
	
	@Autowired
    private JavaMailSender emailSender;
	
	@Value("${spring.mail.username}")
	private String mailUserName;
	
	@Autowired
    private SpringTemplateEngine templateEngine;
		
	@Value("${template.img.verify.g-play}")
	private String gPlay;
	
	@Value("${template.img.verify.i-play}")
	private String iPlay;
	
	@Value("${template.img.verify.monexo-logo}")
	private String monexoLogo;
	
	@Autowired
	private StatusTableRepository statusTableRepository;
	
	@Value("${t-c.mon-rep-path}")
	private String monRepPath;
	
	@Value("${spring.profiles.active}")
	private String profile;
	
	@Autowired
	private PortfolioStatusRepository portfolioStatusRepository;
	
	
	private static final Logger logger = LogManager.getLogger(UserService.class);

	public ResponsePacket<Object> sendOtp(SignUpRequest request) {
		String phoneNo = null;
		String text = null;

		if (null != request) {
			phoneNo = request.getPhoneNo();
		}

		if (!StringUtils.isBlank(request.getEmail())) {
			if (!ApplicationUtils.checkIfEmailValid(request.getEmail())) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
						"Please Enter Valid EmailId");
			} else if (!StringUtils.isBlank(request.getPhoneNo())) {
				if (!ApplicationUtils.checkIfMobileValid(request.getPhoneNo())) {
					return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
							"Please Enter Valid PhoneNumber");
				}
			}
		}
		/*
		 * TODO ask to Sachin for this condition.
		 */
		try {
			// if partner already exists with this same number then do not create a new partner account
			if(request.getUserType() != null && request.getUserType().equalsIgnoreCase("p")) {
				
				List<UserDetails> userAlreadyPartner = userDetailRepository.getPartnerListByPhonenumber(request.getPhoneNo());
				
				if(userAlreadyPartner != null && !userAlreadyPartner.isEmpty()) {
					return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
							MonexoConstant.USER_ALREADY_EXIST_AS_PARTNER);
				}
			}
			
			
			UserDetails userDetails = this.userDetailRepository.getUserByPanAndMobile(request.getPan(),
					request.getPhoneNo());

			if (null != userDetails) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
						MonexoConstant.USER_ALREADY_EXIST_TRY_LOGIN);
			}
			//if user onboard then check referBy CID is valid or invalid
			if(null != request.getReferBy()) {
				UserDetails referedUser = this.userDetailRepository.findByReferCustomerId(request.getReferBy());
				if(referedUser == null) {
					return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
							MonexoConstant.REFER_BY_USER_IS_INVALID);
				}
				
			}
			text = getOtpText();
			if (null != phoneNo && null ==  request.getReferBy()) {
				
				this.client.sendOtp(feedid, phoneNo, text, username, password, senderid);
			}

			PanDetails panDetails2 = this.panRepository.getPanDetailsByPanNumber(request.getPan());
			if (panDetails2 == null)

				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
						MonexoConstant.PAN_NUMBER_DOES_NOT_EXISTS);

			panDetails2.setAadharNumber(request.getAadharNumber());
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 15);
			panDetails2.setExpireAt(calendar.getTime());
			panDetails2.setEmail(request.getEmail());
			panDetails2.setMobile(phoneNo);
			if(null == panDetails2.getGender() || panDetails2.getGender().isEmpty())
				panDetails2.setGender(request.getGender());//gender get from FE as per new requirement if db doest have gender
			panDetails2.setOtp(StringUtils.substringBetween(text, "Your verification code is ", ".  Thank you for"));
			this.panRepository.save(panDetails2);

			Map<String, Object> templateObject = new HashMap<>();
			templateObject.put("customerName", " " + panDetails2.getFullName() + ",");
			templateObject.put("sendOtp", true);
			templateObject.put("otp", panDetails2.getOtp());
			templateObject.put("subject", "otp");
			String userType = "";
			if(request.getUserType()!=null && request.getUserType().equalsIgnoreCase("p")) {
				userType = request.getUserType();
			}
			if(request.getReferBy() == null) {
				try {
					emailServiceImpl.sendOtpOrVerifyMail( templateObject,userType,request.getEmail());
				} catch (Exception e) {
					logger.info("Signup Send OTP Email Error ::: " + e);
				}
			}
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
					MonexoConstant.OTP_SENT_SUCCESSFULLY);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			logger.error("UserService Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.OTP_FAILED_PLEASE_CHECK_YOUR_MOBILE_NUMBER);
		}

	}

	@SuppressWarnings("null")
	public ResponsePacket<Object> sendLoginOtp(LoginRequest request, boolean isLoginOtp) {
		String phoneNo = null;
		String text = null;
		String userType = "";

		List<UserDetails> userDetailsList = new ArrayList<>();
		if (null != request) {
			phoneNo = request.getPhoneNo();
		}

		if (null != phoneNo && request.getUserType()==null ) {
			userType = "I";
			userDetailsList = this.userDetailRepository.getCustomerIdListByPhonenumberAndInverter(phoneNo);
		}
		if(request.getUserType()!=null && request.getUserType().equalsIgnoreCase("p") && null != phoneNo) {
			userType = "P";
			userDetailsList = this.userDetailRepository.getCustomerIdListByPhonenumberAndPartner(phoneNo);
		}
		if( userDetailsList.isEmpty() && request.getUserType()!=null && request.getUserType().equalsIgnoreCase("p")) {
			userDetailsList = this.userDetailRepository.getCustomerIdListByPhonenumberAndInverter(phoneNo);
			if(null != userDetailsList && !userDetailsList.isEmpty()) {
				return new ResponsePacket<Object>(phoneNo, MonexoConstant.statusCode.get("204"),
						MonexoConstant.USER_IS_INVESTOR);
			}
		}

		if ((null != userDetailsList && !userDetailsList.isEmpty()) || request.isNewMobileOtp()) {
			text = getOtpText();
			
			Login login = loginRepository.findByMobileNumber(phoneNo);
			if(isLoginOtp) {
				if (login != null) {
					Calendar cal = Calendar.getInstance();
					cal.setTime(login.getUpdateDate());
					cal.add(Calendar.MINUTE, 1);
					cal.add(Calendar.SECOND, 30);
					Date updateDate = cal.getTime();
					Date now = new Date();
					if(now.before(updateDate)) {
						return new ResponsePacket<Object>(phoneNo, MonexoConstant.statusCode.get("204"),
								MonexoConstant.WAIT_TIME);
					}
				}
			}
			
			this.client.sendOtp(feedid, phoneNo, text, username, password, senderid);
			if (login == null)
				login = new Login();
			String substring = StringUtils.substringBetween(text, "Your verification code is ", ".  Thank you for");
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 15);
			login.setExpireAt(calendar.getTime());
			
			login.setOtp(substring);
			login.setPhoneNumber(phoneNo);
			login.setValidity(1800);
			this.loginRepository.save(login);

			Map<String, Object> templateObject = new HashMap<>();
			templateObject.put("customerName", ",");
			templateObject.put("sendOtp", true);
			templateObject.put("otp", login.getOtp());
			templateObject.put("subject", "otp");

			try {
				emailServiceImpl.sendOtpOrVerifyMail( templateObject,userType,userDetailsList.get(0).getEmail());
			} catch (Exception e) {
				logger.info("Login Send OTP Email Error ::: {}", e);
			}

			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
					MonexoConstant.OTP_SENT_SUCCESSFULLY);
		}
		return new ResponsePacket<Object>(phoneNo, MonexoConstant.statusCode.get("204"),
				MonexoConstant.USER_DOES_NOT_EXIST_PLEASE_TRY_TO_REGISTER_FIRST);
	}

	public ResponsePacket<Object> verifyLoginOtp(VerifyLoginOTPRequest request) {

		/* Validate Request Packet */
		String mobileNumber = request.getMobileNumber();
		String otp = request.getOtp();

		Login login = this.loginRepository.findByMobileNumber(mobileNumber);

		if (null != login) {
			Date currentDate = new Date();
			Date expireDate = login.getExpireAt();
			if (currentDate.compareTo(expireDate) > 0 || TextUtils.isEmpty(login.getOtp())) {
				logger.info( "Login Time :: Otp Expired:::  Current Date = {}    ExpireDate= {}", currentDate, expireDate);
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.OTP_EXPIRED);
			}
			if (login.getOtp().equalsIgnoreCase(otp)) {
				/* User Register with jwt */
				DAOUser newUser = userDaoJwtRepo.findByUsername(mobileNumber);
				if (newUser == null) {
					UUID uuid = UUID.randomUUID();
					newUser = new DAOUser();
					String recordId = uuid.toString();
					newUser.setRecordId(recordId);
					newUser.setPassword(bcryptEncoder.encode(recordId));
					newUser.setUsername(mobileNumber);
					newUser.setTokenClear(false);
				}
				login.setOtp(null);
				if(request.getIp()!=null) {
					login.setIp(request.getIp());	
				}
				loginRepository.save(login);
				if (request.isNewMobileOtp()) {
					logger.info("This {} is new mobile number for verify otp ", mobileNumber);
					UserDetails userDetails = userDetailRepository.findByCustomerId(request.getCustomerId());
					if (userDetails != null) {
						userDetails.setJwtUser(newUser);
						userDetailRepository.save(userDetails);
						logger.info("JWT User save for new Mobile number ");
					}
				}
				
				JwtResponse jwtResponse = jwtUserDetailsService.authentication(newUser.getUsername(),
						newUser.getRecordId());
				return new ResponsePacket<Object>(jwtResponse, MonexoConstant.statusCode.get("200"),
						MonexoConstant.OTP_VERIFICATION_SUCCESSFUL);
			} else {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.INVALID_OTP);
			}
		} else {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),
					MonexoConstant.INVALID_MOBILE_NUMBER_AND_OTP_COMBINATION);
		}

	}

	private String getOtpText() {
		StringBuilder sb = new StringBuilder();
		sb.append("Your verification code is ");
		Random rnd = new Random();
		int number = rnd.nextInt(999999);
		String formattedNumber = String.format("%06d", number);
		sb.append(formattedNumber);
		sb.append(".  Thank you for choosing us. -Monexo");
		logger.info("OTP Message :: {} ", sb.toString());
		return sb.toString();
	}

	public ResponsePacket<Object> updateProfile(UpdateRequest request) throws Exception {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {

			if (request.getCustomerId() == null) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			UserDetails userdetails = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (userdetails == null) {
				throw new Exception(MonexoConstant.PLEASE_CHECK_THE_CUSTOMERID);
			}

			SalesForceResponsePacket sfResponse = salesforceService.updateProfile(request);
			msg = sfResponse.getStatusMessage();
			code = sfResponse.getStatusCode();
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
				PanDetails pan = userdetails.getPanDetails();
				pan.setEmail(request.getEmail());
				pan.setMobile(request.getPhoneNumber());
				pan.setAadharNumber(request.getAadharNumber());
				panRepository.save(pan);

				DAOUser newUser = jwtUserRepo.findByUsername(pan.getMobile());
				if (newUser == null) {
					newUser = new DAOUser();
					String recordId = UUID.randomUUID().toString();
					newUser.setRecordId(recordId);
					newUser.setPassword(bcryptEncoder.encode(recordId));
					newUser.setTokenClear(false);
					newUser.setUsername(pan.getMobile());
				}
				userdetails.setEmail(request.getEmail());
				userdetails.setPhoneNumber(request.getPhoneNumber());
				userdetails.setJwtUser(newUser);
				userdetails.setAadharNumber(request.getAadharNumber());
				JwtResponse jwtResponse = jwtUserDetailsService.authentication(newUser.getUsername(),
						newUser.getRecordId());
				userdetails.setJwtResponse(jwtResponse);
				userDetailRepository.save(userdetails);
				data = userdetails;
				logger.info("Update profile done");
			} else {
				logger.info("Failed to Update profile ");
			}

		} catch (Exception e) {
			logger.error("Error ::: " + e + "   " + e.getMessage());
			code = "400";
			msg = MonexoConstant.FAILED;
		}
		responseData.setData(data);
		responseData.setMessage(msg);
		responseData.setStatusCode(code);
		logger.info("Resposne ::: " + responseData);
		return responseData;

	}

	@SuppressWarnings("unused")
	public Object getAllDeatails(String customerId) throws Exception {
		try {
			UserDetailsResponse userDetailsResponse = userDetailRepository.getProfileDetails(customerId);

			if (userDetailsResponse == null) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			
			StatusTable statusTable = statusTableRepository.findByCustomerId(customerId);
			
			String enableDialogFiled = "No";
			
			if(statusTable !=null) {
				if(statusTable.getAdhaarVerificationDetails().equalsIgnoreCase("0")){
					enableDialogFiled = "E-KYC";
				}
				else if(statusTable.getSip().equalsIgnoreCase("0")) {
					enableDialogFiled = "SIP";
				}
				else if(statusTable.getMip().equalsIgnoreCase("0")){
					enableDialogFiled = "MIP";
				}
				else if(statusTable.getAutoInvestment().equalsIgnoreCase("0")) {
					enableDialogFiled = "AutoInvest";
				}
			}

			NomineeDetails nomineeDetailsByCustomerId = nomineeDeatailsRepository
					.getNomineeDetailsByCustomerId(customerId);
			BankAccountDetailsResponse accountDetailsResponse = bankDetailsSaveRepository
					.getbankAccountDetails(customerId);
			Boolean mipData = mipRepository.getMipData(customerId);
			OfficeAddressResponse officeAddressResponse = officeAddressRepository.getOfficeAddress(customerId);
			ResidenceAddressResponse residenceAddressResponse = residenceAddressRepository
					.getResidenceAddress(customerId);

			String stage = userDetailRepository.getState(customerId);
			UserDetails userDetails = userDetailRepository.findByCustomerId(customerId);
			ScreenState screnScreenState = userDetails.getScreenState();
			HashMap<String, Object> response = new HashMap<>();
			response.put("profileDetails", userDetailsResponse);
			response.put("bankAccountDetails", accountDetailsResponse);
			response.put("officeAddress", officeAddressResponse);
			response.put("mip", mipData);
			response.put("residenceAddress", residenceAddressResponse);
			response.put("nomineeDetails", nomineeDetailsByCustomerId);
			response.put("userStage", screnScreenState.getState());
			response.put("panDetails", userDetails.getPanDetails());
			response.put("is_partner", userDetails.isPartner());
			response.put("is_employee", userDetails.isEmployee());
			response.put("is_investor", userDetails.isInvestor());
			response.put("enableDialogFiled",enableDialogFiled);
			return response;
		} catch (Exception e) {
			logger.error("UserService Error ::: " + e.getMessage(), e);
			if (e.getMessage().contains("valid customerId"))
				throw new Exception(e.getMessage());
			throw new Exception(MonexoConstant.FAILED);
		}
	}

	public boolean deleteUserDetailsByMobile(String phoneNumber) throws Exception {
		List<UserDetails> list = userDetailRepository.getCustomerIdListByPhonenumber(phoneNumber);
		if (list.size() == 0) {
			throw new Exception("Already deleted");

		}
		try {
			for (UserDetails userDetails : list)
				userDetailRepository.delete(userDetails);
			return true;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}

	}

	public void userTokenClear(String username, boolean tokenClear) {
		DAOUser user = userDaoJwtRepo.findByUsername(username);
		if (user != null) {
			user.setTokenClear(tokenClear);
			userDaoJwtRepo.save(user);
		}

	}

	public boolean getTokenClear(String username) {
		Boolean tokenClear = userDaoJwtRepo.getTokenClear(username);
		return tokenClear == null ? false : tokenClear;

	}

	public String[] getEMailList(List<UserDetails> list) {
		HashSet<String> uniqueEmail = new HashSet<>();
		for (UserDetails user : list)
			if(!TextUtils.isEmpty(user.getEmail()))
			uniqueEmail.add(user.getEmail());
		String arr[] = new String[uniqueEmail.size()];
		uniqueEmail.toArray(arr);
		return arr;

	}
	
	public ResponsePacket<Object> getJwtTokenBySfUser(String userName,Boolean sfUser) {
		DAOUser newUser = jwtUserRepo.findByUsername(userName);
		if(newUser == null || newUser.getSfUser() ==null || !newUser.getSfUser()) {
			return new ResponsePacket<Object>(null,"204","invalid credentials.");
		}
		return new ResponsePacket<Object>(jwtUserDetailsService.authentication(newUser.getUsername(),
				newUser.getRecordId()),"200","JWT Token");
	}
	
	public ResponsePacket<Object> updateUserType(UserTypeUpdateRequest request) {
		
		logger.info("updateUserType started Customer_id ::: {} ", request.getCustomerId());
		//Get userDetails From DB by CustomerID if not exit then retrun Invalid User otherwise update UserType and save
		UserDetails userDetail = userDetailRepository.findByCustomerId(request.getCustomerId());
		
		if(userDetail == null) {
			logger.info("updateUserType-> Customer_Id is not exist ::: {} ", request.getCustomerId());
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.INVALID_CUSTOMER_ID);
		}
		
		userDetail.setEmployee(request.isEmployee());
		userDetail.setPartner(request.isPartner());
		userDetail.setInvestor(request.isInvestor());
		
		userDetailRepository.save(userDetail);
		
		logger.info("updateUserType-> UserDetails updated on DB for this user Customer_id ::: {} ", request.getCustomerId());
		
		return new ResponsePacket<>(null, MonexoConstant.statusCode.get("200"),
				MonexoConstant.UPDATED_SUCCESSFULLY);
		
	}
	
	public ResponsePacket<Object> getAutoLoginByUser(String userName) {
		
		//Base64 Decoded from userName
		byte[] decodedBytes = Base64.decodeBase64(userName);
		
		String decoded = new String(decodedBytes);
		
		logger.info("getAutoLoginByUser-> after Decoded Id::: {} ", decoded);
		
		//Get CustomerIdPrefix from decoded between predefine String 
		String customerIdPrefix = StringUtils.substringBetween(decoded, MonexoConstant.ENCODED_START, MonexoConstant.ENCODED_MIDDEL);
		//Get CustomerIdPostfixx from decoded between predefine String 
		String customerIdPostfix = StringUtils.substringBetween(decoded, MonexoConstant.ENCODED_MIDDEL, MonexoConstant.ENCODED_END);
		
		//Merge CustomerID and assing UserName
		userName = customerIdPrefix + "-" + customerIdPostfix;
		
		logger.info("getAutoLoginByUser-> customer_Id::: {} ", userName);
		
		UserDetails user = userDetailRepository.findByCustomerId(userName);
		
		if(user == null || user.getPhoneNumber() == null || user.getPhoneNumber().isEmpty()) {
			logger.info("getAutoLoginByUser-> user Not exist on DB ::: {} ", userName);
			return new ResponsePacket<>(null,"204",MonexoConstant.CUSTOMERID_NOT_EXISTED);
		}
		
		DAOUser newUser = jwtUserRepo.findByUsername(user.getPhoneNumber());
		if(newUser == null) {
			logger.info("getAutoLoginByUser-> Invalid customer_id ::: {} ", userName);
			return new ResponsePacket<>(null,"204","invalid credentials.");
		}
		return new ResponsePacket<>(jwtUserDetailsService.authentication(newUser.getUsername(),
				newUser.getRecordId()),"200","JWT Token");
	}
	
	public ResponsePacket<Object> osUpdate(OsUpdateRequest request) {
		
		UserDetails userDetails = this.userDetailRepository.findByCustomerId(request.getCustomerId());
		
		if(userDetails.getOsType() == null || userDetails.getOsType().isEmpty()) {
			userDetails.setOsType(request.getOsType());
			this.userDetailRepository.save(userDetails);
		}
		
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
				MonexoConstant.SUCCESS);
		
	}
	
	public ResponsePacket<Object> appsFlyIdUpdate(AppsFlyRequest request) {
			
			UserDetails userDetails = this.userDetailRepository.findByCustomerId(request.getCustomer_user_id());
			
			if((userDetails.getAppsflyerId() == null || userDetails.getAppsflyerId().isEmpty()) && (request.getAppsflyer_id() != null)) {
				userDetails.setAppsflyerId(request.getAppsflyer_id());
				this.userDetailRepository.save(userDetails);
				logger.info("appsFlyId is updated for this user ::: {} ", request.getCustomer_user_id());
			}else {
				logger.info("appsFlyId is already updated for this user ::: {} ", request.getCustomer_user_id());
			}
			
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
					MonexoConstant.SUCCESS);
			
		}
	
	
	public ResponsePacket<Object> flyEventcount(SalesforceEventRequest request) {
		logger.info("SalesforceEventRequest Request entered: :: {}", request );
		try {
		if(request != null) {
				if(request.getMonsiptrans()!= null) {
					for(Monsiptran monsiptran : request.getMonsiptrans()){
						FlyEventSfEntity flyEventSipEntity = new FlyEventSfEntity();
						flyEventSipEntity.setCid(monsiptran.getCid());
						flyEventSipEntity.setEventName(MonexoConstant.MONTHLY_SIP);
						flyEventSipEntity.setCreatedDate(request.getDate());
						flyEventSipEntity.setData(String.valueOf(monsiptran.getAmount()));
						flyEventSfRepository.save(flyEventSipEntity);	
						logger.info("monsiptran ROW :: {}", monsiptran);
				}
			}
		}	
		
		List<FlyEventSfEntity> entities = flyEventSfRepository.getAllFlyData();
		
		if(entities != null) {
			String eventkey;			
			for(FlyEventSfEntity entity : entities) {
					eventkey = MonexoConstant.MONTHLY_SIP;
					try {   
						FlyyRequest flyyRequest = new FlyyRequest();
						logger.info("Flyy {} Request entered: ",eventkey);
						flyyRequest.setExt_user_id(entity.getCid());
						flyyRequest.setEvent_key(eventkey);
						flyyRequest.setEvent_data(" { \"amount\" : "+ Double.parseDouble(entity.getData()) + "}");
						logger.info("Flyy {} exited: ", eventkey);
						logger.info("Event Trigger for Flyy data: " + flyyRequest);
						flyyTriggerService.flyyTrigger(flyyRequest);
						flyEventSfRepository.updateflag(entity.getCid(), entity.getId(),true);
					} catch (Exception e) {
						logger.error("Error for Flyy event trigger " + e.getMessage() + "  " + e);
					}
				}
			}
			
			logger.info("SalesforceEventRequest Exited");
			
		}catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					"please send valid Request");
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
				MonexoConstant.SUCCESS);	
	}
	
	public ResponsePacket<Object> flyEventcountTest(SfTestReq request) {
		logger.info("SalesforceEventRequest Request entered: :: {}");
	
		try {
		List<FlyEventSfEntity> entities = flyEventSfRepository.getAllFlyDataTest(request.getDate());
		
		if(entities != null) {
			String eventkey;			
			for(FlyEventSfEntity entity : entities) {
				if(entity.getEventName().equals(MonexoConstant.INVEST_LOAN)) {
					eventkey = MonexoConstant.INVEST_LOAN;
					
					for(int i=0; i< Integer.parseInt(entity.getData()) - request.getVar() ;i++) {
						try {   
								FlyyRequest flyyRequest = new FlyyRequest();
								logger.info("Flyy {} Request entered: ",eventkey);
								flyyRequest.setExt_user_id(entity.getCid());
								flyyRequest.setEvent_key(eventkey);
								flyyRequest.setEvent_data(" { \"amount\" : "+ Double.parseDouble(entity.getData()) + "}");
								logger.info("Flyy {} exited: ", eventkey);
								logger.info("Event Trigger for Flyy data: " + flyyRequest);
								flyyTriggerService.flyyTrigger(flyyRequest);
							} catch (Exception e) {
								logger.error("Error for Flyy event trigger " + e.getMessage() + "  " + e);
						}
					}
				}
			}
		}
			
			logger.info("SalesforceEventRequest Exited");
			
		}catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),"please send valid Request");
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),
				MonexoConstant.SUCCESS);	
	}
	
	
	public void dailyInvesterReport() {
			logger.info("dailyInvesterReport Request entered: :: {}");
			try {
				String userId  = userDetailRepository.findIdByUserName(MonexoConstant.W_USER_NAME);
				logger.info("Wylth userId :: {} ",userId);
				
				String fileName = null;
				String profileName = null;
				
				
				Calendar c = Calendar.getInstance();
				c.add(Calendar.DATE, -1);
		        Date yesterday = c.getTime();
		        
		        LocalDate localDate = LocalDate.now().minusDays(1);
	    		String yesDay = localDate.getDayOfMonth() 
	    						+ MonexoConstant.UNDERSCORE 
	    						+ localDate.getMonthValue() 
	    						+ MonexoConstant.UNDERSCORE 
	    						+ localDate.getYear(); 
				
	    		List<UserDetails> userDetails = this.userDetailRepository.findByWealtyReferId(userId,yesterday);
				
	    		if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
    			}else {
    				profileName = MonexoConstant.UAT;
    			}
	    		
	    		fileName = dailyRepPath
										+ MonexoConstant.DAILY_INVESTER_REPORT_WYLTH 
											+ MonexoConstant.UNDERSCORE 
											+ profileName
											+ MonexoConstant.UNDERSCORE
											+ yesDay
											+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
					System.setProperty("javax.xml.transform.TransformerFactory",
						"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
		        	XSSFWorkbook workbook = new XSSFWorkbook();
		        	XSSFSheet sheet = workbook.createSheet("Daily_Invester_Report_Details");
		  
		        	Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
		        		data.put("1",new Object[] { "SN","Customer Id", "Customer Name", "PAN" });
		        
		        	for(int i=0,j=2; i<userDetails.size();i++,j++) {
		        		data.put(String.valueOf(j),new Object[] {
		        				i+1+"",
		        				userDetails.get(i).getCustomerId(), 
		        				userDetails.get(i).getFullName(), 
		        				userDetails.get(i).getPanDetails().getPan()
		        		});	
		        	}
		        	Set<String> keyset = data.keySet();
		        	int rownum = 0;
		        	for (String key : keyset) {
		            	Row row = sheet.createRow(rownum++);
		            	Object[] objArr = data.get(key);
		            	int cellnum = 0;
		            	for (Object obj : objArr) {
		                	Cell cell = row.createCell(cellnum++);
		                	if (obj instanceof String)
		                    	cell.setCellValue((String)obj);
		                	else if (obj instanceof Integer)
		                		cell.setCellValue((Integer)obj);
		                	else if (obj instanceof Double)
		                		cell.setCellValue((Double)obj);
		                	else if (obj instanceof Float)
		                		cell.setCellValue((Float)obj);
		                	else if (obj instanceof Boolean)
		                		cell.setCellValue((Boolean)obj);
		            	}
		        	}
		        	try {
		            	FileOutputStream out = new FileOutputStream(new File(fileName));
		            	workbook.write(out);
		            	out.close();
		        	}
		        	catch (Exception e) {
		        		logger.info("error :: {} ",e.getMessage());
		        	}
		        
		        if(new File(fileName).exists()) {
		    	  	emailServiceImpl.sendInvesterReportMail(fileName,yesDay,MonexoConstant.DAILY);
		       	}else {
		    	   	logger.info("File Not Found :: {} ",fileName);   
		       	}	
		    
				logger.info("dailyInvesterReport Exited :: {} ");
			}catch (Exception e) {
				 logger.error("dailyInvesterReport Error :: {} ",e.getMessage());
			}
		}
	
	public void monthlyInvesterReport() {
		logger.info("monthlyInvesterReport Request entered: :: {}");
		try {
			String userId  = userDetailRepository.findIdByUserName(MonexoConstant.W_USER_NAME);
			String profileName = null;
			
			logger.info("Wylth userId :: {} ",userId);
			LocalDate localDate = LocalDate.now().minusDays(1);
    		String yesDay = localDate.getDayOfMonth() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getMonthValue() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getYear(); 
    		
    		LocalDate lastMonthDate = LocalDate.now().minusMonths(1);
    		
    		String currentMonthYear = "01-"+lastMonthDate.getMonthValue() +"-"+lastMonthDate.getYear() ;
			
    		MonthlyInvesterUserDetails monthlyInvesterUserDetails = salesforceService.monthlyInvesterReportSF(userId);
    		ArrayList<Lsr> userDetails = monthlyInvesterUserDetails.getData().getLsr();
			
    		if(profile.equalsIgnoreCase("prod")){
    			profileName = MonexoConstant.PROD;
			}else {
				profileName = MonexoConstant.UAT;
			}
    		
    		String fileName = monRepPath
										+ MonexoConstant.MONTHLY_INVESTER_REPORT_WYLTH 
										+ MonexoConstant.UNDERSCORE 
										+ profileName
										+ MonexoConstant.UNDERSCORE
										+ yesDay
										+ MonexoConstant.XLSX; 
			
			logger.info("FileName :: {} ", fileName);
			
				System.setProperty("javax.xml.transform.TransformerFactory",
					"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
			
	        	XSSFWorkbook workbook = new XSSFWorkbook();
	        	XSSFSheet sheet = workbook.createSheet("Monthly_Invester_Report_Details");
	  
	        	Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
	        		data.put("1",new Object[] { "SN","Customer Id","Customer Name","PAN","Opening Balance in the Month", "Closing Balance",
	        									"Net Income Received in the Month","Net Income Paid in the Month","Net Yield in the Month",
	        									"Net Additions/ Withdrawal for the Month","Write-off","Report Month"});
	        		
	        	for(int i=0,j=2; i<userDetails.size();i++,j++) {
	        		data.put(String.valueOf(j),new Object[] {
	        				String.valueOf(i+1),
	        				userDetails.get(i).getCustomerId(), 
	        				userDetails.get(i).getCustomerName(), 
	        				userDetails.get(i).getPanNum(),
	        				userDetails.get(i).getOpeningBal(),
	        				userDetails.get(i).getClosingBalance(),
	        				userDetails.get(i).getNetIncRec(),
	        				userDetails.get(i).getNetIncPaid(),
	        				userDetails.get(i).getNetYield(),
	        				userDetails.get(i).getNetAddWithd(),
	        				userDetails.get(i).getWriteOff(),
	        				String.valueOf(currentMonthYear)
	        		});	
	        	}
	        	
	        	Set<String> keyset = data.keySet();
	        	int rownum = 0;
	        	for (String key : keyset) {
	            	Row row = sheet.createRow(rownum++);
	            	Object[] objArr = data.get(key);
	            	int cellnum = 0;
	            	for (Object obj : objArr) {
	                	Cell cell = row.createCell(cellnum++);
	                	if (obj instanceof String)
	                    	cell.setCellValue((String)obj);
	                	else if (obj instanceof Integer)
	                		cell.setCellValue((Integer)obj);
	                	else if (obj instanceof Double)
	                		cell.setCellValue((Double)obj);
	                	else if (obj instanceof Float)
	                		cell.setCellValue((Float)obj);
	                	else if (obj instanceof Boolean)
	                		cell.setCellValue((Boolean)obj);
	            	}
	        	}
	        	try {
	            	FileOutputStream out = new FileOutputStream(new File(fileName));
	            	workbook.write(out);
	            	out.close();
	        	}
	        	catch (Exception e) {
	        		logger.info("error :: {} ",e.getMessage());
	        	}
	        
	        if(new File(fileName).exists()) {
	    	  	emailServiceImpl.sendInvesterReportMail(fileName,yesDay,MonexoConstant.MONTHLY);
	       	}else {
	    	   	logger.info("File Not Found :: {} ",fileName);   
	       	}	
	    
			logger.info("monthlyInvesterReport Exited :: {} ");
		}catch (Exception e) {
			 logger.error("monthlyInvesterReport Error :: {} ",e.getMessage());
		}
	}
	
	public void surveyInvestorReport() {
		logger.info("surveyInvestorReport Request entered: :: {}");
		try {
			
			String fileName = null;
			String profileName = null;
			
			
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -1);
	        Date yesterday = c.getTime();
	        
	        LocalDate localDate = LocalDate.now().minusDays(1);
	        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
	        String endDate=localDate.format(dtf);
	        
    		String yesDay = localDate.getDayOfMonth() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getMonthValue() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getYear(); 
			System.out.println("yesDay:::::::"+yesDay);
    		List<SurveyResponseEntity> surveyResponse=this.surveyResponseRepository.getSurveyRespData(endDate,"i");
			logger.info("surveyResponse size "+surveyResponse.size());
    		if(!surveyResponse.isEmpty()){
				String startDate=null;
				for(SurveyResponseEntity sre:surveyResponse) {
					if(startDate == null)
						startDate=sre.getStartDate();
				}
				
				if(profile.equalsIgnoreCase("prod")){
					profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
				
				fileName = surveyRepPath
										+ MonexoConstant.INVESTOR_SURVEY_REPORT
											+ MonexoConstant.UNDERSCORE 
											+ profileName
											+ MonexoConstant.UNDERSCORE
											+ yesDay
											+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
					System.setProperty("javax.xml.transform.TransformerFactory",
						"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
					XSSFWorkbook workbook = new XSSFWorkbook();
					XSSFSheet sheet = workbook.createSheet("Survey_Invester_Report_Details");
		
					Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
						data.put("1",new Object[] { "SN","Customer Id", "Question", "Response" });
				
					for(int i=0,j=2; i<surveyResponse.size();i++,j++) {
						data.put(String.valueOf(j),new Object[] {
								i+1+"",
								surveyResponse.get(i).getCustomer_id(), 
								surveyResponse.get(i).getQuestion(),
								surveyResponse.get(i).getResponse()
								
						});	
					}
					Set<String> keyset = data.keySet();
					System.out.println("keyset ::::"+keyset);
					int rownum = 0;
					for (String key : keyset) {
						Row row = sheet.createRow(rownum++);
						Object[] objArr = data.get(key);
						int cellnum = 0;
						for (Object obj : objArr) {
							System.out.println("obj::::::::::"+obj);
							Cell cell = row.createCell(cellnum++);
							if (obj instanceof String)
								cell.setCellValue((String)obj);
							else if (obj instanceof Integer)
								cell.setCellValue((Integer)obj);
							else if (obj instanceof Double)
								cell.setCellValue((Double)obj);
							else if (obj instanceof Float)
								cell.setCellValue((Float)obj);
							else if (obj instanceof Boolean)
								cell.setCellValue((Boolean)obj);
						}
					}
					try {
						FileOutputStream out = new FileOutputStream(new File(fileName));
						System.out.println("out initiated");
						workbook.write(out);
						System.out.println("workbook.write(out);");
						out.close();
						System.out.println("out.close()");
					}
					catch (Exception e) {
						logger.info("error :: {} ",e.getMessage());
					}
				
				if(new File(fileName).exists()) {
					emailServiceImpl.sendSurveyReportMail(fileName,startDate,endDate,MonexoConstant.INVESTOR_SURVEY);
				}else {
					logger.info("File Not Found :: {} ",fileName);   
				}	
			
				logger.info("surveyInvestorReport Exited :: {} ");
			}else{
				logger.info("report generates only after Survey ends");
			}
		}catch (Exception e) {
			 logger.error("surveyInvestorReport Error :: {} ",e.getMessage());
		}
	}

	public void quizInvestorReport() {
		logger.info("quizInvestorReport Request entered: :: ");
		try {
			
			String fileName = null;
			String profileName = null;
			
			
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -1);
	        Date yesterday = c.getTime();
	        
	        LocalDate localDate = LocalDate.now().minusDays(1);
	        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
	        String endDate=localDate.format(dtf);
	        
    		String yesDay = localDate.getDayOfMonth() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getMonthValue() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getYear(); 
			System.out.println("yesDay:::::::"+yesDay);
    		List<QuizResponseEntity> quizResponse=this.quizResponseRepository.getQuizRespData(endDate,"i");
			logger.info("quiz response size "+quizResponse.size());
			if(!quizResponse.isEmpty()) {
	    		String startDate=null;
	    		for(QuizResponseEntity sre:quizResponse) {
	    			if(startDate == null)
	    				startDate=sre.getStartDate();
	    		}
	    		if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
	    		
	    		fileName = surveyRepPath
										+ MonexoConstant.INVESTOR_QUIZ_REPORT
											+ MonexoConstant.UNDERSCORE 
											+ profileName
											+ MonexoConstant.UNDERSCORE
											+ yesDay
											+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
					System.setProperty("javax.xml.transform.TransformerFactory",
						"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
		        	XSSFWorkbook workbook = new XSSFWorkbook();
		        	XSSFSheet sheet = workbook.createSheet("Quiz_Invester_Report_Details");
		  
		        	Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
		        		data.put("1",new Object[] { "SN","Customer Id", "Question", "Response" });
		        
		        	for(int i=0,j=2; i<quizResponse.size();i++,j++) {
		        		data.put(String.valueOf(j),new Object[] {
		        				i+1+"",
		        				quizResponse.get(i).getCustomer_id(), 
		        				quizResponse.get(i).getQuestion(),
		        				quizResponse.get(i).getResponse()
		        				
		        		});	
		        	}
		        	Set<String> keyset = data.keySet();
		        	int rownum = 0;
		        	for (String key : keyset) {
		            	Row row = sheet.createRow(rownum++);
		            	Object[] objArr = data.get(key);
		            	int cellnum = 0;
		            	for (Object obj : objArr) {
		            		System.out.println("obj::::::::::"+obj);
		                	Cell cell = row.createCell(cellnum++);
		                	if (obj instanceof String)
		                    	cell.setCellValue((String)obj);
		                	else if (obj instanceof Integer)
		                		cell.setCellValue((Integer)obj);
		                	else if (obj instanceof Double)
		                		cell.setCellValue((Double)obj);
		                	else if (obj instanceof Float)
		                		cell.setCellValue((Float)obj);
		                	else if (obj instanceof Boolean)
		                		cell.setCellValue((Boolean)obj);
		            	}
		        	}
		        	try {
		            	FileOutputStream out = new FileOutputStream(new File(fileName));
		            	System.out.println("out initiated");
		            	workbook.write(out);
		            	System.out.println("workbook.write(out);");
		            	out.close();
		            	System.out.println("out.close()");
		        	}
		        	catch (Exception e) {
		        		logger.info("error :: {} ",e.getMessage());
		        	}
		        
		        if(new File(fileName).exists()) {
		    	  	emailServiceImpl.sendQuizReportMail(fileName,startDate,endDate,MonexoConstant.INVESTOR_QUIZ);
		       	}else {
		    	   	logger.info("File Not Found :: {} ",fileName);   
		       	}	
		    
				logger.info("quizInvestorReport Exited :: {} ");
			}else {
				logger.info("report generated only after quiz ends");
			}	
		}catch (Exception e) {
			 logger.error("quizInvestorReport Error :: {} ",e.getMessage());
		}
	}
	
	public void surveyPartnerReport() {
		logger.info("surveyPartnerReport Request entered: :: {}");
		try {
			
			String fileName = null;
			String profileName = null;
			
			
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -1);
	        Date yesterday = c.getTime();
	        
	        LocalDate localDate = LocalDate.now().minusDays(1);
	        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
	        String endDate=localDate.format(dtf);
	        
    		String yesDay = localDate.getDayOfMonth() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getMonthValue() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getYear(); 
			System.out.println("yesDay:::::::"+yesDay);
    		List<SurveyResponseEntity> surveyResponse=this.surveyResponseRepository.getSurveyRespData(endDate,"p");
			logger.info("surveyResponse size "+surveyResponse.size());
			if(!surveyResponse.isEmpty()) {
	    		String startDate=null;
	    		for(SurveyResponseEntity sre:surveyResponse) {
	    			if(startDate == null)
	    				startDate=sre.getStartDate();
	    		}
	    		if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
	    		
	    		fileName = surveyRepPath
										+ MonexoConstant.PARTNER_SURVEY_REPORT
											+ MonexoConstant.UNDERSCORE 
											+ profileName
											+ MonexoConstant.UNDERSCORE
											+ yesDay
											+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
					System.setProperty("javax.xml.transform.TransformerFactory",
						"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
		        	XSSFWorkbook workbook = new XSSFWorkbook();
		        	XSSFSheet sheet = workbook.createSheet("Survey_Partner_Report_Details");
		  
		        	Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
		        		data.put("1",new Object[] { "SN","Customer Id", "Question", "Response" });
		        
		        	for(int i=0,j=2; i<surveyResponse.size();i++,j++) {
		        		data.put(String.valueOf(j),new Object[] {
		        				i+1+"",
		        				surveyResponse.get(i).getCustomer_id(), 
		        				surveyResponse.get(i).getQuestion(),
		        				surveyResponse.get(i).getResponse()
		        				
		        		});	
		        	}
		        	Set<String> keyset = data.keySet();
		        	int rownum = 0;
		        	for (String key : keyset) {
		            	Row row = sheet.createRow(rownum++);
		            	Object[] objArr = data.get(key);
		            	int cellnum = 0;
		            	for (Object obj : objArr) {
		            		System.out.println("obj::::::::::"+obj);//remove this in prod
		                	Cell cell = row.createCell(cellnum++);
		                	if (obj instanceof String)
		                    	cell.setCellValue((String)obj);
		                	else if (obj instanceof Integer)
		                		cell.setCellValue((Integer)obj);
		                	else if (obj instanceof Double)
		                		cell.setCellValue((Double)obj);
		                	else if (obj instanceof Float)
		                		cell.setCellValue((Float)obj);
		                	else if (obj instanceof Boolean)
		                		cell.setCellValue((Boolean)obj);
		            	}
		        	}
		        	try {
		            	FileOutputStream out = new FileOutputStream(new File(fileName));
		            	System.out.println("out initiated");//remove this in prod
		            	workbook.write(out);
		            	System.out.println("workbook.write(out);");//remove this in prod
		            	out.close();
		            	System.out.println("out.close()");//remove this in prod
		        	}
		        	catch (Exception e) {
		        		logger.info("error :: {} ",e.getMessage());
		        	}
		        
		        if(new File(fileName).exists()) {
		    	  	emailServiceImpl.sendSurveyReportMail(fileName,startDate,endDate,MonexoConstant.PARTNER_SURVEY);
		       	}else {
		    	   	logger.info("File Not Found :: {} ",fileName);   
		       	}	
		    
				logger.info("surveyPartnerReport Exited :: {} ");
			}else {
				logger.info("report generated only after Survey ends");
			}	
		}catch (Exception e) {
			 logger.error("surveyPartnerReport Error :: {} ",e.getMessage());
		}
	}

	public void quizPartnerReport() {
		logger.info("quizPartnerReport Request entered: :: {}");
		try {
			
			String fileName = null;
			String profileName = null;
			
			
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -1);
	        Date yesterday = c.getTime();
	        
	        LocalDate localDate = LocalDate.now().minusDays(1);
	        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("dd-MM-yyyy");
	        String endDate=localDate.format(dtf);
	        
    		String yesDay = localDate.getDayOfMonth() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getMonthValue() 
    						+ MonexoConstant.UNDERSCORE 
    						+ localDate.getYear(); 
			System.out.println("yesDay:::::::"+yesDay);
    		List<QuizResponseEntity> quizResponse=this.quizResponseRepository.getQuizRespData(endDate,"p");
			logger.info("quiz response size "+quizResponse.size());
			if(!quizResponse.isEmpty()) {
	    		String startDate=null;
	    		for(QuizResponseEntity sre:quizResponse) {
	    			if(startDate == null)
	    				startDate=sre.getStartDate();
	    		}
	    		if(profile.equalsIgnoreCase("prod")){
	    			profileName = MonexoConstant.PROD;
				}else {
					profileName = MonexoConstant.UAT;
				}
	    		
	    		fileName = surveyRepPath
										+ MonexoConstant.PARTNER_QUIZ_REPORT
											+ MonexoConstant.UNDERSCORE 
											+ profileName
											+ MonexoConstant.UNDERSCORE
											+ yesDay
											+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
					System.setProperty("javax.xml.transform.TransformerFactory",
						"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
		        	XSSFWorkbook workbook = new XSSFWorkbook();
		        	XSSFSheet sheet = workbook.createSheet("Quiz_Partner_Report_Details");
		  
		        	Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
		        		data.put("1",new Object[] { "SN","Customer Id", "Question", "Response" });
		        
		        	for(int i=0,j=2; i<quizResponse.size();i++,j++) {
		        		data.put(String.valueOf(j),new Object[] {
		        				i+1+"",
		        				quizResponse.get(i).getCustomer_id(), 
		        				quizResponse.get(i).getQuestion(),
		        				quizResponse.get(i).getResponse()
		        				
		        		});	
		        	}
		        	Set<String> keyset = data.keySet();
		        	int rownum = 0;
		        	for (String key : keyset) {
		            	Row row = sheet.createRow(rownum++);
		            	Object[] objArr = data.get(key);
		            	int cellnum = 0;
		            	for (Object obj : objArr) {
		            		System.out.println("obj::::::::::"+obj);
		                	Cell cell = row.createCell(cellnum++);
		                	if (obj instanceof String)
		                    	cell.setCellValue((String)obj);
		                	else if (obj instanceof Integer)
		                		cell.setCellValue((Integer)obj);
		                	else if (obj instanceof Double)
		                		cell.setCellValue((Double)obj);
		                	else if (obj instanceof Float)
		                		cell.setCellValue((Float)obj);
		                	else if (obj instanceof Boolean)
		                		cell.setCellValue((Boolean)obj);
		            	}
		        	}
		        	try {
		            	FileOutputStream out = new FileOutputStream(new File(fileName));
		            	System.out.println("out initiated");
		            	workbook.write(out);
		            	System.out.println("workbook.write(out);");
		            	out.close();
		            	System.out.println("out.close()");
		        	}
		        	catch (Exception e) {
		        		logger.info("error :: {} ",e.getMessage());
		        	}
		        
		        if(new File(fileName).exists()) {
		    	  	emailServiceImpl.sendQuizReportMail(fileName,startDate,endDate,MonexoConstant.PARTNER_QUIZ);
		       	}else {
		    	   	logger.info("File Not Found :: {} ",fileName);   
		       	}	
		    
				logger.info("quizPartnerReport Exited :: {} ");
			}else {
				logger.info("report generated only after quiz ends");
			}	
		}catch (Exception e) {
			 logger.error("quizPartnerReport Error :: {} ",e.getMessage());
		}
	}	

	public ResponsePacket<Object> portfolioTabStatus() {
		logger.info("portfolioTabStatus Seervice Request entered:");
		List<PortfolioStatus> list = null;
		try {
				list = portfolioStatusRepository.findAll();
				logger.info("list ::{} ",list);	
		}catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),"No Data Found");
		}
		return new ResponsePacket<Object>(list, MonexoConstant.statusCode.get("200"),
				MonexoConstant.SUCCESS);	
	}
	
	public ResponsePacket<Object> getCityBylocation(LocationRequest request) {
		logger.info("location Request Packet :: {}", request);

		String msg = "";
		String code = "";
		Object data = null;
		NominatimResponse nominatimResponse = new NominatimResponse();
		LocationData locationData=new LocationData();
		String city=null;
		String trimCity=null;
		try {
			// create request URL for nominatim
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(reverseGeoCoding)
			        .queryParam("format", "json")
			        .queryParam("lat", request.getLat())
			        .queryParam("lon", request.getLng())
			        .encode()
			        .toUriString();
			logger.info("geoLocation API=== {}", urlTemplate);

			HttpEntity<LocationRequest> entity = new HttpEntity<>(request);
			String response = restTemplate.exchange(urlTemplate, HttpMethod.GET, entity, String.class).getBody();
			logger.info("geoLocation Response from nominatim=== {}", response);
			
			nominatimResponse =new Gson().fromJson(response, NominatimResponse.class);  // convert String response into NominatimResponse Class
			logger.info("NominationResponse class  ::::{}", nominatimResponse);
			NominatimAddress address=nominatimResponse.getAddress();
			//
			if(nominatimResponse.getError() != null) {       //check nominatimResponse have error
				data = null;
				code = MonexoConstant.statusCode.get("200");
				msg =nominatimResponse.getError();
			}else if(address == null ||(address.getState_district() == null && address.getDistrict() == null)) { //in some responses, address is null
				data = null;
				code = MonexoConstant.statusCode.get("200");
				msg = MonexoConstant.NO_DATA_FOUND;
			}else {
				city = address.getState_district();
				if(city == null)
					city = address.getDistrict();
				
				trimCity=city.replace(" District", "");
				
				locationData.setAddress(nominatimResponse.getDisplay_name());
				locationData.setCity(trimCity);
				locationData.setCustomerId(request.getCustomerId());
				locationData.setLat(nominatimResponse.getLat());
				locationData.setLng(nominatimResponse.getLon());
				locationData.setPincode(address.getPostcode()); 
				
				this.locationRepository.save(locationData);
				logger.info("location data saved in db");
				
				data = "location data saved in db";
				code = MonexoConstant.statusCode.get("200");
				msg = MonexoConstant.SUCCESS;
			}	
		}catch(Exception e) {
			logger.info("error :::::::{}",e.getMessage());
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("400"),e.getMessage());
		}
		return new ResponsePacket<Object>(data,code,msg);
	}

	public ResponsePacket<Object> getAgentcode(AgentCoderequest request) {
		
		logger.info("agentcode request entered   :::{}",request);
		try {
			UserDetails userdetails = userDetailRepository.findByCustomerId(request.getCustomerId());
			userdetails.setAgent_code(request.getAgentCode());
			userdetails.setRefer_code(request.getReferCode());
			userDetailRepository.save(userdetails);
			logger.info("agentcode saved in db");
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("Agentcode error :::{}",e.getMessage());
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_SAVE);
		}
		
	}

	
	public ResponsePacket<Object> savedeeplink(Deeplink request) {
		logger.info("deeplink request entered   :::{}",request);
		try {
			Deeplink deeplink=deeplinkRepository.findbyCustomerid(request.getCustomerId(),request.getPid(),request.getDeep_link_value(),request.getC());
			System.out.println("deeplink db response "+deeplink);
			if(deeplink == null){
				System.out.println("new user entered");
				Deeplink newdeeplink=new Deeplink();
				newdeeplink.set_retargeting(request.is_retargeting());
				newdeeplink.setC(request.getC());
				newdeeplink.setCustomerId(request.getCustomerId());
				newdeeplink.setDeep_link_value(request.getDeep_link_value());
				newdeeplink.setPid(request.getPid());
				newdeeplink.setCount(1);
				System.out.println("new user entered "+newdeeplink);
				deeplinkRepository.save(newdeeplink);
				logger.info("deeplink saved in db");
				return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
			}
				System.out.println("existing user entered");
				int count=deeplink.getCount();
				count++;
				System.out.println("existing user count"+ count);
				
				deeplink.set_retargeting(request.is_retargeting());
				deeplink.setC(request.getC());
				deeplink.setCustomerId(request.getCustomerId());
				deeplink.setDeep_link_value(request.getDeep_link_value());
				deeplink.setPid(request.getPid());
				deeplink.setCount(count);
				deeplinkRepository.save(deeplink);
			
			logger.info("deeplink saved in db");
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("deeplink  error :::{}",e.getMessage());
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
}
