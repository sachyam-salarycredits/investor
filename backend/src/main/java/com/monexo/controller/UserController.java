package com.monexo.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import javax.transaction.Transactional;
import javax.validation.Valid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.repository.query.Param;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.AppRatingTable;
import com.monexo.entity.BankDetails;
import com.monexo.entity.DAOUser;
import com.monexo.entity.Deeplink;
import com.monexo.entity.FlyyReferByData;
import com.monexo.entity.HistoryQuizData;
import com.monexo.entity.HistoryQuizResponseEntity;
import com.monexo.entity.PaymentLinkRedirectTable;
import com.monexo.entity.QuizData;
import com.monexo.entity.QuizResponseEntity;
import com.monexo.entity.SipLumpsumData;
import com.monexo.entity.SipNachResponse;
import com.monexo.entity.pennydrop.PennyDropAPIResponse;
import com.monexo.entity.pennydrop.PennyDropPaymentResponse;
import com.monexo.entity.sip.Sip;
import com.monexo.entity.SurveyResponseEntity;
import com.monexo.repository.AppRatingRepository;
import com.monexo.repository.BankDetailRepository;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.FlyyReferByDataRepository;
import com.monexo.repository.HistoryQuizRepository;
import com.monexo.repository.HistoryQuizResponseRepository;
import com.monexo.repository.PaymentLinkRedirectRepository;
import com.monexo.repository.PennyDropRepository;
import com.monexo.repository.QuizDataRepository;
import com.monexo.repository.QuizResponseRepository;
import com.monexo.repository.SipLumpsumRepository;
import com.monexo.repository.SipNachRepository;
import com.monexo.repository.SurveyResponseRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AgentCoderequest;
import com.monexo.request.AppsFlyRequest;
import com.monexo.request.CommonRequest;
import com.monexo.request.CustomerIdRequest;
import com.monexo.request.DashboardSummaryRequest;
import com.monexo.request.DeleteUserAPIRequest;
import com.monexo.request.LocationRequest;
import com.monexo.request.LoginRequest;
import com.monexo.request.OsUpdateRequest;
import com.monexo.request.PartnerClientRequest;
import com.monexo.request.SalesforceEventRequest;
import com.monexo.request.SfTestReq;
import com.monexo.request.SignUpRequest;
import com.monexo.request.UpdateRequest;
import com.monexo.request.UserTypeUpdateRequest;
import com.monexo.request.VerifyLoginOTPRequest;
import com.monexo.request.Withdrawal;
import com.monexo.response.NominatimResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SipLumpsumResponse;
import com.monexo.service.AppsFlyerService;
import com.monexo.serviceimpl.CSVToSql;
import com.monexo.serviceimpl.EmailServiceImpl;
import com.monexo.serviceimpl.SchedularService;


@RestController
public class UserController extends BaseController {

	private static final Logger logger = LogManager.getLogger(StatusCheckController.class);
	
	@Autowired
	private AmazonS3 s3client;
	
	@Autowired
	private PennyDropRepository pennyDropRepository;
	
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	AppsFlyerService appsFlyerService;
	
	@Autowired
	FlyyReferByDataRepository flyyReferByDataRepository;
	
	@Autowired
	SurveyResponseRepository surveyResponseRepo;
	
	@Autowired
	QuizResponseRepository quizResponseRepository;
	
	@Autowired
	HistoryQuizResponseRepository historyquizResponseRepository; 
	
	@Autowired
	private QuizDataRepository  quizDataRepository;
	
	@Autowired
	private HistoryQuizRepository historyQuizRepository;
	
	@Autowired
	private SipNachRepository sipNachRepository;
	@Autowired
	private PaymentLinkRedirectRepository paymentLinkRedirectRepository;
	
	@Autowired
	SipLumpsumRepository slRepo;
	
	@Autowired
	private SchedularService schedularService;
	
	@Autowired
	private BankDetailRepository banksDataRepository;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired
	private AppRatingRepository appRatingRepository;
	
	@Value("${serverDown.mail.to}")
	private String to;
	
	@Value("${template.img.verify.redirect_view}")
	private String redirect_View;
	
	@Value("${cloud.aws.application.bucket.name}")
	private String bucketName;

	@Value("${cloud.aws.folder.sip-nach}")
	private String folder;
	
	@PostMapping("/signup/sendOtp")
	public ResponsePacket<Object> sendSignUpOtp(@RequestBody SignUpRequest request) {

		try {
			logger.info("signup -> sendOtp Request Packet :: " + request);
			ResponsePacket<Object> response = this.userService.sendOtp(request);
			logger.info("signup ->sendOtp Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("sendSignUpOtp Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	@PostMapping(path = "/signup/verifyOtp", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> verifySignUpOtp(@RequestBody CustomerIdRequest request) {
		try {
			logger.info("signup->verifyOtp Request Packet :: " + request);
			ResponsePacket<Object> response = this.customerIdService.verifyOtp(request);
			logger.info("signup->verifyOtp Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("verifySignUpOtp Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}

	}

	@PostMapping("/login/sendOtp")
	public ResponsePacket<Object> sendLoginOtp(@RequestBody @Valid LoginRequest request) {

		try {
			logger.info("login->sendOtp Request Packet :: " + request);
			ResponsePacket<Object> response = this.userService.sendLoginOtp(request, true);
			logger.info("login->sendOtp Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("sendLoginOtp Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/login/auth-sendOtp")
	public ResponsePacket<Object> authSendLoginOtp(Authentication authentication,
			@RequestBody @Valid LoginRequest request) {
		return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
//		try {
//			/* condition add due to VAPT issue */
//			if (!request.isNewMobileOtp()) {
//				Object authObj = commonService.getAuthMobile(authentication, request.getPhoneNo());
//				if (authObj instanceof ResponsePacket) {
//					return (ResponsePacket<Object>) authObj;
//				}
//				request.setPhoneNo((String) authObj);
//			}
//			logger.info("login->auth-sendOtp Request Packet :: " + request);
//			ResponsePacket<Object> response = this.userService.sendLoginOtp(request, false);
//			logger.info("login->auth-sendOtp Response Packet :: " + response);
//			return response;
//		} catch (Exception e) {
//			logger.error("auth-sendLoginOtp Error ::: " + e.getMessage(), e);
//			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
//		}
	}

	@PostMapping("/login/verifyOtp")
	public ResponsePacket<Object> verifyLoginOtp(@RequestBody @Valid VerifyLoginOTPRequest request) {

		try {
			logger.info("login->sendOtp Request Packet :: " + request);
			ResponsePacket<Object> response = this.userService.verifyLoginOtp(request);
			logger.info("login->sendOtp Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("verifyLoginOtp Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}

	}

	@SuppressWarnings("unchecked")
	@PostMapping("/login/auth-verifyOtp")
	public ResponsePacket<Object> authVerifyLoginOtp(Authentication authentication,
			@RequestBody @Valid VerifyLoginOTPRequest request) {

		try {
			Object authObj = commonService.getAuthMobile(authentication, request.getMobileNumber());
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			request.setMobileNumber((String) authObj);
			logger.info("login->auth-verifyOtp Request Packet :: " + request);
			ResponsePacket<Object> response = this.userService.verifyLoginOtp(request);
			logger.info("login->auth-verifyOtp Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("auth - verifyLoginOtp Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}

	}

	// To get List of Customer_Ids

	@SuppressWarnings("unchecked")
	@GetMapping("/listOfCustomer")
	public Object getListOfCustomerIds(Authentication authentication, @RequestParam String phoneNumber) {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			Object authObj = commonService.getAuthMobile(authentication, phoneNumber);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			phoneNumber = (String) authObj;
			if (StringUtils.isNullOrEmpty(phoneNumber)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_PHONENUMBER);
			}
		} catch (Exception e) {
			responseData.setMessage(MonexoConstant.PLEASE_ENTER_VALID_PHONENUMBER);
			responseData.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
			logger.error("getListOfCustomerIds Error ::: " + e.getMessage(), e);
			return responseData;
		}
		Object getlistofIds = customerIdsService.getlistofIds(phoneNumber, true);

		return getlistofIds;
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/listOfPartnerCustomer")
	public Object getListOfPartnerCustomerIds(Authentication authentication, @RequestParam String phoneNumber) {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			Object authObj = commonService.getAuthMobile(authentication, phoneNumber);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			phoneNumber = (String) authObj;
			if (StringUtils.isNullOrEmpty(phoneNumber)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_PHONENUMBER);
			}
		} catch (Exception e) {
			responseData.setMessage(MonexoConstant.PLEASE_ENTER_VALID_PHONENUMBER);
			responseData.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
			logger.error("getListOfCustomerIds Error ::: " + e.getMessage(), e);
			return responseData;
		}
		Object getlistofIds = customerIdsService.getlistofIds(phoneNumber, false);

		return getlistofIds;
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getUserState")
	public ResponsePacket<Object> saveCustomerstage(Authentication authentication, @RequestParam String customerId)
			throws Exception {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			customerId = (String) authObj;
			logger.info("getUserState customerId:: " + customerId);
			if (StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_CUSTOMERID);
			}
		} catch (Exception e) {
			responseData.setMessage(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			responseData.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
			return responseData;
		}
		ResponsePacket<Object> resposne = customerStageService.getCustomerstate(customerId);
		logger.info("getUserState resposne:: " + resposne);
		return resposne;

	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getuserDetails")
	public ResponsePacket<Object> getProfileData(Authentication authentication, @RequestParam String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			customerId = (String) authObj;
			logger.info("getuserDetails customerId:: " + customerId);
			ResponsePacket<Object> response = new ResponsePacket<Object>(userService.getAllDeatails(customerId),
					MonexoConstant.statusCode.get("200"), MonexoConstant.GETUSERDETAILS);
			logger.info("getuserDetails response:: " + response);
			return response;
		} catch (Exception e) {
			logger.error("getProfileData Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.CUSTOMERID_NOT_EXISTED);

		}
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/updateProfile")
	public ResponsePacket<Object> updateProfile(Authentication authentication, @RequestBody UpdateRequest request)
			throws Exception {

		Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
		if (authObj instanceof ResponsePacket) {
			return (ResponsePacket<Object>) authObj;
		}
		request.setCustomerId((String) authObj);
		logger.info("updateProfile request Packet:: " + request);
		ResponsePacket<Object> updateProfile = userService.updateProfile(request);
		logger.info("updateProfile response:: " + updateProfile);
		return updateProfile;
	}

	@PostMapping("/jwt-logout")
	public ResponsePacket<Object> logut(Authentication authentication) throws Exception {
		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String mobile = userDetails.getUsername();
		try {
			userService.userTokenClear(mobile, true);
			return new ResponsePacket<Object>(null, "200", "Successfully logout.");
		} catch (Exception e) {
			logger.info("Logouut ::Error : " + e);
			return new ResponsePacket<Object>(null, "402", "Faild to logout");
		}
	}

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/withdrawal", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> withdrawal(Authentication authentication, @RequestBody List<Withdrawal> request) {

		logger.info("started withdrawal controller {}", request);
		// if request id empty then retrun error message
//		if(request.isEmpty()) {
//			return new ResponseEntity<>(new ResponsePacket<>(null,"204",MonexoConstant.PLEASE_TRY_AGAIN), HttpStatus.OK);
//		}
		// if API is not call between 9 AM to 11 PM then send error message
		LocalTime time = LocalTime.now();
		LocalTime start = LocalTime.parse("09:00:00");
		LocalTime stop = LocalTime.parse("23:00:00");
		if (!(time.isAfter(start) && time.isBefore(stop))) {
			logger.info("withdrawal :: is not call between 9AM to 11PM CustomerIs :: {}",
					request.get(0).getCustomerId());
			return new ResponseEntity<>(new ResponsePacket<>(null, "400", MonexoConstant.WITHDRAWAL_PERMITTED_9_TO_11),
					HttpStatus.OK);
		}

		try {

			Object authObj = commonService.getAuthCustomerIdWithdrawalList(authentication, request);
			if (authObj != null) {
				return new ResponseEntity<>((ResponsePacket<Object>) authObj, HttpStatus.OK);
			}
			// get PennyDrop data from DB using user CustomerID
			PennyDropAPIResponse pennyDropValidAcc = pennyDropRepository
					.findByCustomerId(request.get(0).getCustomerId());
			// if pennyDropValidAcc is not null and Bank account number is changed less then
			// 72 hours then send Error message
			if (null != pennyDropValidAcc) {
				logger.info("withdrawal :: Bank Account number is changed less then 72 hours or not CustomerIs :: {}",
						request.get(0).getCustomerId());
				PennyDropPaymentResponse pennyDropPaymentResponseValidAcc = pennyDropValidAcc
						.getPaymentTransactionResp().getMsgBdy().getPaymentRes();
				// get last bank account changed Date
				Date lastUpdate = pennyDropPaymentResponseValidAcc.getLastUpdate();
				if (lastUpdate != null) {
					Date currentDate = new Date();
					long hours = Math.abs(commonService.getHoursBetweenDates(lastUpdate, currentDate));
					if (hours < 72) {
						logger.info(
								"withdrawal :: Bank Account number is changed less then 72 hours :: {} CustomerIs :: {}",
								hours, request.get(0).getCustomerId());
						return new ResponseEntity<>(
								new ResponsePacket<>(null, "400", MonexoConstant.WITHDRAWAL_PERMITTED_AFTER_72_HOURS),
								HttpStatus.OK);
					}
				}
			}

			return new ResponseEntity<>(salesforceServiceImpl.withdrawal(request), HttpStatus.OK);
		} catch (Exception e) {
			logger.error("withdrawal Error ::: {}", e.getMessage());
			return new ResponseEntity<>(new ResponsePacket<>(null, "204", MonexoConstant.FAILED_TO_SAVE),
					HttpStatus.OK);
		}
	}

	@GetMapping("/deleteUsersByMobile/{mobile}")
	public ResponsePacket<Object> deleteUserDetailsByPan(@PathVariable String mobile) {
		try {
			String msg = "Deleted";
			boolean isDeleted = userService.deleteUserDetailsByMobile(mobile);
			if (!isDeleted)
				msg = "Not Deleted";
			return new ResponsePacket<Object>(isDeleted, MonexoConstant.statusCode.get("200"), msg);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("getProfileData Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@Autowired
	private CSVToSql cSVToSql;

	@GetMapping("/hitBankDataCsvFile")
	public ResponsePacket<Object> hitBankDataCsvFile() {
		try {
			Runnable r = () -> {
				try {
					cSVToSql.csvToIfcBankData();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			};
			Thread t = new Thread(r);
			t.start();

			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), "Success");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("getProfileData Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@Autowired
	CSVToSql csvSql;

	@GetMapping("/prod-data/{fileName}")
	public ResponsePacket<Object> sendMail(@PathVariable String fileName) {
		try {

			if (fileName.equals("pan")) {
				csvSql.pan();
			} else if (fileName.equals("user")) {
				csvSql.user();
			} else if (fileName.equals("bank")) {
				csvSql.csvToBankDetails();
			} else if (fileName.equals("kyc")) {
				csvSql.csvToAadharVerification();
			} else if (fileName.equals("jwt1")) {
				csvSql.jwtGenerate();
			} else if (fileName.equals("officeAddress")) {
				csvSql.csvToOfficeAddress();
			} else if (fileName.equals("sip")) {
				csvSql.csvToSIP();
			} else if (fileName.equals("residanceAddress")) {
				csvSql.csvToResidanceAddress();
			} else if (fileName.equals("mip")) {
				csvSql.csvToMIP();
			} else if (fileName.equals("auto")) {
				csvSql.csvToAutoInvestment();
			}

			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), "Success");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("getProfileData Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}
	
	@GetMapping("/prod-mip-data-update")
	public ResponsePacket<Object> MIPDataUpdate() {
		try {
			csvSql.MIPDataUpdate();
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), "Success");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :: {} MIP updateData on controller Error ::: {} ", e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}
	
	@GetMapping("/prod-mipFlag-updateJava")
	public ResponsePacket<Object> MIPFlagDataUpdate() {
		try {
			csvSql.MIPFlagDataUpdate();
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), "Success");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :: {} MIP updateData on controller Error ::: {} ", e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}
	
	@GetMapping("/prod-mip-man-diff")
	public ResponsePacket<Object> MIPDataManDiff() {
		try {
			csvSql.MIPDataDiff();
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), "Success");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :: {} MIP updateData on controller Error ::: {} ", e.getMessage(), e);
			return new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@GetMapping("/getAppVersion")
	public ResponsePacket<Object> getAppVersion() {
		return commonService.appVersion("invester");
	}

	@GetMapping("/getAppVerPartner")
	public ResponsePacket<Object> getAppVerPartner() {
		return commonService.appVersion("partner");
	}

	@GetMapping("/getAppVerBorrower")
	public ResponsePacket<Object> getAppVerBorrower() {
		return commonService.appVersion("borrower");
	}

	@GetMapping(value = "/jwtTokenBySfUser")
	public ResponsePacket<Object> getJwtTokenBySfUser(@RequestHeader("username") String username) {
		try {
			return userService.getJwtTokenBySfUser(username, true);
		} catch (Exception e) {
			logger.error("Error :: {} jwtTokenBySfUser Error ::: {}", e.getMessage(), e);
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@GetMapping("/test-for-enc-dec")
	public ResponsePacket<Object> testForEnc() {
		CommonRequest comm = new CommonRequest();
		comm.setCustomerId("CID-898982323");
		comm.setEnable(true);

		CommonRequest comm2 = new CommonRequest();
		comm2.setCustomerId("CID-90909090");
		comm2.setEnable(true);
		List<CommonRequest> list = new ArrayList<>();
		list.add(comm2);
		list.add(comm);

		String data = new Gson().toJson(list);
		HashMap<String, Object> res = new HashMap();
		res.put("encrypt", commonService.encrypt(data));
		res.put("decrypt", commonService.decrypt((String) res.get("encrypt")));

		res.put("base64enc", commonService.getBase64UIDemandForEnc(list));
		res.put("base64dec", commonService.getBase64UIDemandForDec((String) res.get("base64enc")));

		ResponsePacket<Object> response = new ResponsePacket<Object>(res, "200", "Test API");
		return response;
	}

	// This API use for update userType from salesforce
	@PostMapping("/updateUserType")
	public ResponsePacket<Object> updateUserType(Authentication authentication,
			@RequestBody UserTypeUpdateRequest userType) {

		try {
			logger.info("updateUserType-> UserType request :: {}", userType);
			ResponsePacket<Object> response = this.userService.updateUserType(userType);
			logger.info("updateUserType-> UserType Response Packet :: {} ", response);
			return response;
		} catch (Exception e) {
			logger.error("Error :: {} updateUserType-> UserType Error ::: {}", e.getMessage(), e);
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	@PostMapping(value = "/autoLoginByUser")
	public ResponsePacket<Object> autoLoginByUser(@RequestBody CommonRequest request) {
		try {
			logger.info("autoLoginByUser-> Customer request :: {}", request.getCustomerId());
			return userService.getAutoLoginByUser(request.getCustomerId());
		} catch (Exception e) {
			logger.error("Error :: {} autoLoginByUser Error ::: {} ", e.getMessage(), e);
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@PostMapping(path = "/onboardMail", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> onboardMail(Authentication authentication, @RequestBody CustomerIdRequest request) {
		try {
			logger.info("onboardMail->referby Request Packet :: {}", request);
			return customerIdService.referByMail(request);
		} catch (Exception e) {
			logger.error("onboardMail:::referby Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}

	}

	@PostMapping(path = "/deleteUserOnUat", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> deleteUserOnUat(@RequestBody DeleteUserAPIRequest request) {
		try {
			logger.info("deleteUserOnUat-> Request Packet :: {}", request);
			return customerIdService.deleteUserOnUat(request);
		} catch (Exception e) {
			logger.error("deleteUserOnUat-> Request Packet Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}

	}

	@PostMapping(path = "/partnerClient", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getPartnerClient(Authentication authentication,
			@RequestBody PartnerClientRequest request) {
		try {
			logger.info("partnerClient Request Packet :: {}", request);
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			return salesforceServiceImpl.getPartnerClient(request);
		} catch (Exception e) {
			logger.error("partnerClient:: Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@PostMapping(path = "/dashboardSummary", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getDashboardSummary(Authentication authentication,
			@RequestBody DashboardSummaryRequest request) {
		try {
			logger.info("dashboardSummary Request Packet :: {}", request);
			// Object authObj = commonService.getAuthCustomerId(authentication,
			// request.getCustomerId());
			// if(authObj instanceof ResponsePacket) {
			// return (ResponsePacket<Object>) authObj;
			// }
			return salesforceServiceImpl.getDashboardSummary(request);
		} catch (Exception e) {
			logger.error("dashboardSummary:: Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@PostMapping(path = "/getOffer", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getOfferByCId(@RequestBody PartnerClientRequest request) {
		try {
			logger.info("Fly getOffer Request Packet :: {}", request.getCustomerId());
			return flyyTriggerService.getOfferByCId(request.getCustomerId());
		} catch (Exception e) {
			logger.error("fly getOffer:: Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@PostMapping(path = "/businessIncrease", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getBusinessIncrease(Authentication authentication,
			@RequestBody PartnerClientRequest request) {
		try {
			logger.info("businessIncrease Request Packet :: {}", request);
//			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
//			if(authObj instanceof  ResponsePacket) {
//				return (ResponsePacket<Object>) authObj;
//			}
			return salesforceServiceImpl.getBusinessIncrease(request);
		} catch (Exception e) {
			logger.error("businessIncrease:: Error {} ", e.getMessage());
			return new ResponsePacket<>(false, MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}

	@PostMapping("/osUpdate")
	public ResponsePacket<Object> osUpdate(Authentication authentication, @RequestBody OsUpdateRequest request) {

		try {
			logger.info("osUpdate Request Packet :: {}", request);
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			ResponsePacket<Object> response = this.userService.osUpdate(request);
			logger.info("osUpdate Response Packet :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("osUpdate Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	@GetMapping("/setSegementForUser")
	public Object setSegementForUser(@RequestParam String customerId) {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			logger.info("SegementForUser Request Packet :: {}", customerId);
			responseData = flyyTriggerService.updateSegment(customerId);
		} catch (Exception e) {
			logger.info("SegementForUser Error Message :: {} Error ::{}", e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		return responseData;
	}

	@GetMapping("/getSegementByUser")
	public Object getSegementByUser(@RequestParam String customerId) {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			logger.info("getSegementByUser Request Packet :: {}", customerId);
			responseData = flyyTriggerService.getSegmentbyCID(customerId);
		} catch (Exception e) {
			logger.info("getSegementByUser Error Message :: {} Error ::{}", e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		return responseData;
	}

	@GetMapping("/partnerIos")
	public void partnerIos() {
		try {
			logger.info("getSegementByUser Request Packet :: {}");
			appsFlyerService.appsFlySaveCSV(MonexoConstant.PARTNER_IOS_APP_ID);
		} catch (Exception e) {
			logger.info("partnerIos Error Message :: {} Error ::{}", e.getMessage(), e);
		}
	}

	@GetMapping("/partnerAndroid")
	public void partnerAndroid() {
		try {
			logger.info("partnerAndroid Request Packet :: {}");
			appsFlyerService.appsFlySaveCSV(MonexoConstant.PARTNER_ANDROID_APP_ID);
		} catch (Exception e) {
			logger.info("partnerAndroid Error Message :: {} Error ::{}", e.getMessage(), e);
		}
	}

	@GetMapping("/investerIos")
	public void investerIos() {
		try {
			logger.info("investerIos Request Packet :: {}");
			appsFlyerService.appsFlySaveCSV(MonexoConstant.INVESTER_IOS_APP_ID);
		} catch (Exception e) {
			logger.info("investerIos Error Message :: {} Error ::{}", e.getMessage(), e);
		}
	}

	@GetMapping("/investerAndroid")
	public void investerAndroid() {
		try {
			logger.info("investerAndroid Request Packet :: {}");
			appsFlyerService.appsFlySaveCSV(MonexoConstant.INVESTER_ANDROID_APP_ID);
		} catch (Exception e) {
			logger.info("investerAndroid Error Message :: {} Error ::{}", e.getMessage(), e);
		}
	}

	@PostMapping("/appsFlyIdUpdate")
	public ResponsePacket<Object> appsFlyIdUpdate(@RequestBody AppsFlyRequest request) {

		try {
			logger.info("appsFlyIdUpdate Request Packet :: {}", request);
			ResponsePacket<Object> response = this.userService.appsFlyIdUpdate(request);
			logger.info("appsFlyIdUpdate Response Packet :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("appsFlyIdUpdate ::{} Error ::: {}", e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
	@PostMapping("/flyEventcount")
	public ResponsePacket<Object> flyEventcount(Authentication authentication,@RequestBody SalesforceEventRequest request) {

		try {
			logger.info("flyEventcount Entered");
			ResponsePacket<Object> response = this.userService.flyEventcount(request);
			logger.info("flyEventcount Exited Packet :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("flyEventcount Exited");
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
	@GetMapping("/getVideosData")
	public Object getVideosData(@RequestParam(name = "userType", required = false) String userType) {
		ResponsePacket<Object> responseData = new ResponsePacket<>();
		try {
			logger.info("getVideosData API started ::");
			responseData = this.customerIdService.getVideosData(userType);
		}catch (Exception e) {
			logger.info("getVideosData Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		return responseData;
	}
	

	@GetMapping(path = "/getPortfolioDetails")
	public ResponsePacket<Object> getPortfolioDetails(@RequestParam String cid) {
			logger.info("getPortfolioDetails Request Packet :: {}", cid);
			return salesforceServiceImpl.getPortfolioDetails(cid);
	}
	
	@GetMapping("/getReferByData")
	public ResponsePacket<Object> getReferByData(@RequestParam String userName) {
		try {
			FlyyReferByData referByData = flyyReferByDataRepository.findByuserName(userName);
			return new ResponsePacket<Object>(referByData, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	

	@PostMapping("/flyEventcounttest")
	public ResponsePacket<Object> flyEventcounttest(Authentication authentication,@RequestBody SfTestReq request) {
		
		try {
			logger.info("flyEventcount Entered");
			ResponsePacket<Object> response = this.userService.flyEventcountTest(request);
			logger.info("flyEventcount Exited Packet :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("flyEventcount Exited");
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
	
	@GetMapping("/dailyInvesterReport")
	public void dailyInvesterReport() {
			logger.info("dailyInvesterReport Entered");
			this.userService.dailyInvesterReport();
			logger.info("dailyInvesterReport Exited ");
	}
	
	@GetMapping(path = "/portfolioRiskDetails")
	public ResponsePacket<Object> portfolioRiskDetails(@RequestParam String cid) {
			logger.info("portfolioRiskDetails Request Packet :: {}", cid);
			return salesforceServiceImpl.portfolioRiskDetails(cid);
	}
	
	@GetMapping(path = "/monthlyInvesterReport")
	public void monthlyInvesterReport() {
			logger.info("monthlyInvesterReport Request Packet :: {}");
			this.userService.monthlyInvesterReport();
			logger.info("monthlyInvesterReport Exited ");
	}
		
	@GetMapping("/portfolioTabStatus")
	public ResponsePacket<Object> portfolioTabStatus() {
			logger.info("portfolioTabStatus Entered");
			ResponsePacket<Object> response = this.userService.portfolioTabStatus();
			logger.info("portfolioTabStatus Exited Packet :: {}", response);
			return response;
	}
	
	@GetMapping(path = "/getDeleqDetails")
	public ResponsePacket<Object> getDeleqDetails(@RequestParam String cid) {
			logger.info("getDeleqDetails Request Packet :: {}", cid);
			return salesforceServiceImpl.getDeleqDetails(cid);
	}
	
	@GetMapping("/getSurveyData")
	public Object getSurveyData(Authentication authentication,@RequestParam(name = "userType", required = false) String userType,@RequestParam(name = "customer_id")String customer_id) {
		ResponsePacket<Object> responseData = new ResponsePacket<>();
		try {
			logger.info("getSurveyData API started ::");
			Object authObj = commonService.getAuthCustomerId(authentication, customer_id);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			responseData = this.customerIdService.getSurveyData(userType,customer_id);
		}catch (Exception e) {
			logger.info("getSurveyData Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		return responseData;
	}
	
	@GetMapping("/getQuizData")
	public Object getQuizData(Authentication authentication,@RequestParam(name = "userType", required = false) String userType,@RequestParam(name = "customerId")String customer_id) {
		ResponsePacket<Object> responseData = new ResponsePacket<>();
		try {
			logger.info("getQuizData API started ::");
			Object authObj = commonService.getAuthCustomerId(authentication, customer_id);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			responseData = this.customerIdService.getQuizData(userType,customer_id);
		}catch (Exception e) {
			logger.info("getQuizData Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		return responseData;
	}
	
	@PostMapping("/surveyResponse")
	public ResponsePacket<Object> surveyResponse(Authentication authentication,@RequestBody List<SurveyResponseEntity> request) {
		try {
			String customerId=null;
			for (SurveyResponseEntity req:request ) {
			customerId=req.getCustomer_id();
			}
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			this.surveyResponseRepo.saveAll(request);
			logger.info("DB saved answers ::::  "+request);
			return new ResponsePacket<Object>("response saved in db", MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);

		}catch(Exception e) {
			logger.info("surveyResponse Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
				
	}
	@PostMapping("/quizResponse")
	public ResponsePacket<Object> quizResponse(Authentication authentication,@RequestBody List<QuizResponseEntity> req) {
		try {
			String customerId=null;
			for (QuizResponseEntity request:req ) {
			customerId=request.getCustomer_id();
			}
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			this.quizResponseRepository.saveAll(req);
			logger.info("DB saved answers ::::  "+req);
			return new ResponsePacket<Object>("response saved in db", MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("quizResponse Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
	@PostMapping("/getCityBylocation")
	public ResponsePacket<Object> getCityBylocation(Authentication authentication,@RequestBody LocationRequest request){
		logger.info("location API request {} :::", request);
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			ResponsePacket<Object> responseData=this.userService.getCityBylocation(request);
			logger.info("location response packet {} ::: ", responseData);
			return responseData;
		}catch (Exception e) {
			logger.info("Location api Error Message :: {} Error ::{}",e.getMessage(),e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), e.getMessage());
		}
	}
	
	@PostMapping("/getAgentcode")
	public ResponsePacket<Object> getAgentcode(Authentication authentication,@RequestBody AgentCoderequest request) {
		ResponsePacket<Object> response=new ResponsePacket<Object>();
		try {
			logger.info("Agentcode reqest :::::{}"+request);
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			response= userService.getAgentcode(request);
		}catch(Exception e) {
			logger.info("agent code error message"+e.getMessage());
		}
		return response;
	}

	@PostMapping("/savedeeplinkvalue")
	public ResponsePacket<Object> savedeeplinkvalue(Authentication authentication,@RequestBody Deeplink request) {
		ResponsePacket<Object> response=new ResponsePacket<Object>();
		try {
			logger.info("Deeplink reqest :::::{}",request);
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			response= userService.savedeeplink(request);
		}catch(Exception e) {
			logger.info("Deeplink error message"+e.getMessage());
		}
		return response;
	}
	@PostMapping("/shorternUrl")
	public ResponsePacket<Object> shorternUrl(@RequestBody PaymentLinkRedirectTable request) {
		
		try {
			logger.info("PaymentLinkRedirectTable  "+request);
			String paymentKey = commonService.generateRandomString(8);
			System.out.println("paymentKey  "+paymentKey);
			
			PaymentLinkRedirectTable paymentLinkRedirectTable = new PaymentLinkRedirectTable();
			paymentLinkRedirectTable.setCustomerId(request.getCustomerId());
			paymentLinkRedirectTable.setLongUrl(request.getLongUrl());
			paymentLinkRedirectTable.setOrderId(request.getOrderId());
			paymentLinkRedirectTable.setPaymentKey(paymentKey);
			
			paymentLinkRedirectRepository.save(paymentLinkRedirectTable);
			
			return new ResponsePacket<Object>(paymentKey, MonexoConstant.statusCode.get("200"),"paymentUrl shortern completed");
		}catch(Exception e) {
			logger.info("shorternUrl error message"+e.getMessage());
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), e.getMessage());
		}
		
	}
	
	@GetMapping("/paymentLink/{paymentKey}")
	public RedirectView redirectPaymentUrl(@PathVariable String paymentKey) {
		try {	
			logger.info(" paymentKey "+paymentKey);
			String longUrl = paymentLinkRedirectRepository.findByPaymentKey(paymentKey);
			RedirectView redirectView = new RedirectView();
			if(longUrl == null) {
				logger.info("wrong endpoint entered");
				redirectView.setUrl(redirect_View);
				return redirectView;
			}
			redirectView.setUrl(longUrl);
			return redirectView;
		}catch(Exception e) {
			logger.info("redirectPaymentUrl error message"+e.getMessage());
			return null;
		}
	}
	
	@GetMapping("/sipLumpsumData")
	public ResponsePacket<SipLumpsumResponse> sipLumpsumData(@RequestParam String id) {
		try {
			SipLumpsumData data = new SipLumpsumData();
			SipLumpsumResponse res = new SipLumpsumResponse();
			
			data =slRepo.findbyId(id);
			logger.info("sip returns calculation:::"+data);
			
//			res.setAmount(commonService.toIntArr(data.getAmount()));
//			res.setInterestRate(data.getInterestRate());
//			res.setInvestmentTenure(commonService.toIntArr(data.getInvestmentTenure()));
//			res.setReturnsTenure(commonService.toIntArr(data.getReturnsTenure()));
//			res.setInvestmentYears(commonService.monthsToYear(res.getInvestmentTenure(), res.getInvestmentTenure().length));
//			res.setReturnsYears(commonService.monthsToYear(res.getReturnsTenure(), res.getReturnsTenure().length));
			res.setAmount(data.getAmount().split(","));
			res.setInterestRate(data.getInterestRate());
			res.setInvestmentTenure(data.getInvestmentTenure().split(","));
			res.setReturnsTenure(data.getReturnsTenure().split(","));
			res.setInvestmentYears(data.getInvestmentYears().split(","));
			res.setReturnsYears(data.getReturnsYears().split(","));
			logger.info("sip lumpsum response::::::"+res);
			
			return new ResponsePacket<SipLumpsumResponse>(res, MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("Sip lumpsum ERROR:::",e.getMessage(),e);
			return new ResponsePacket<SipLumpsumResponse>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
		 			
	}
	
	@GetMapping("/testCron")
	public void testCron() {
		logger.info("multipleSipPresReport schedular entered ");
		schedularService.multipleSipPresReport();
		logger.info("multipleSipPresReport schedular exited ");
	}
	@GetMapping("/getExcelData")
	public List<SipNachResponse> getExcelData(@RequestParam String fileDate){
		logger.info("excel file location::::"+fileDate);
		List<SipNachResponse> sipNachResponse = new ArrayList<SipNachResponse>();
		try {
			String fileConst = MonexoConstant.NACH_RESPONSE_FILE.replace("{tdy}", fileDate);
			logger.info("NACH_RESPONSE_FILE ::::::::::: "+fileConst);
			S3Object object = s3client.getObject(new GetObjectRequest(bucketName, fileConst));
			
		    InputStream file = object.getObjectContent(); 
		    Workbook workbook = new XSSFWorkbook(file);
		    Sheet sheet = workbook.getSheetAt(0);
		    DataFormatter dataFormatter = new DataFormatter();;
		    Row firstRow = sheet.getRow(0);
            int dateIndex = 0;
            int custIndex = 0;
            int umrnIndex = 0;
            int acIndex = 0;
            int amtIndex = 0;
            int trnxIndex = 0;
            int stsIndex = 0;
            for (Cell cell : firstRow) {
                if (cell.getStringCellValue().equals("TRANSACTION DATE")) {
                	dateIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("MANDATE REFER 1")) {
                	custIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("UMRN NUMBER")) {
                	umrnIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("DEBIT ACCOUNT NUMBER")) {
                	acIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("TRANSACTION AMOUNT")) {
                	amtIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("Customer Transaction Ref No")) {
                	trnxIndex = cell.getColumnIndex();
                }else if (cell.getStringCellValue().equals("STATUS")) {
                	stsIndex = cell.getColumnIndex();
                }
            }
		    for (int n = 1; n < sheet.getPhysicalNumberOfRows(); n++) {
		        Row row = sheet.getRow(n);
		        SipNachResponse sipNachData = new SipNachResponse();
		        int i = 0;//row.getFirstCellNum();
		        
		        sipNachData.setTransactionDate(dataFormatter.formatCellValue(row.getCell(dateIndex)));
		        sipNachData.setCustomerId(dataFormatter.formatCellValue(row.getCell(custIndex)));
		        sipNachData.setUmrnNumber(dataFormatter.formatCellValue(row.getCell(umrnIndex)));
		        sipNachData.setAcNumber(dataFormatter.formatCellValue(row.getCell(acIndex)));
		        sipNachData.setSipAmount(dataFormatter.formatCellValue(row.getCell(amtIndex)));
		        sipNachData.setTrnxRefNum(dataFormatter.formatCellValue(row.getCell(trnxIndex)));
		        sipNachData.setStatus(dataFormatter.formatCellValue(row.getCell(stsIndex)));
		        sipNachResponse.add(sipNachData);
		    }
		    sipNachRepository.saveAll(sipNachResponse);
		    logger.info("data extracted from excel ::: "+ sipNachResponse);
		    return sipNachResponse;
		}catch(Exception e) {
			logger.info("error while get Excel Data ::::"+e.getMessage(),e);
			try {
				String subject = MonexoConstant.SIP_NACH_SUBJECT;
				String subMsg = "SIP Nach Response not updated in S3 bucket";
				Map<String, Object> templateObject = new HashMap<>();
					templateObject.put("customerName", null);
					templateObject.put("message", subMsg);
					String[] toArr = to.split(",");
					emailServiceImpl.sendServerDownMail(templateObject,toArr,subject);
			}catch (Exception ex) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}
			return null;
		}
	    

	}
	
	
	
	@PostMapping("/uploadIfsc")
	public List<BankDetails> uploadIfsc(@RequestParam String filepath) {
		List<BankDetails> bankdetails = new ArrayList<BankDetails>();
		try {
			
			
			FileInputStream file = new FileInputStream(filepath);
			Workbook workbook = new XSSFWorkbook(file);
			DataFormatter dataFormatter = new DataFormatter();
			
			
			Sheet sheet = workbook.getSheetAt(0);
			
			for(int i =1; i< sheet.getPhysicalNumberOfRows(); i++) {
				Row row = sheet.getRow(i);
				
				BankDetails bankDetail = new BankDetails();
				bankDetail.setIfscCode(dataFormatter.formatCellValue(row.getCell(0)));
				bankDetail.setAddress(dataFormatter.formatCellValue(row.getCell(1)));
				bankDetail.setBankName(dataFormatter.formatCellValue(row.getCell(2)));
				bankDetail.setBranch(dataFormatter.formatCellValue(row.getCell(3)));
				bankDetail.setCity1(dataFormatter.formatCellValue(row.getCell(4)));
				bankDetail.setCity2(dataFormatter.formatCellValue(row.getCell(5)));
				bankDetail.setPhone(dataFormatter.formatCellValue(row.getCell(6)));
				bankDetail.setState(dataFormatter.formatCellValue(row.getCell(7)));
				bankDetail.setStdCode(dataFormatter.formatCellValue(row.getCell(8)));
				bankDetail.setBankCode(dataFormatter.formatCellValue(row.getCell(9)));
				
				bankdetails.add(bankDetail);
			}
			banksDataRepository.saveAll(bankdetails);
			System.out.println("bank details exract:::::::"+bankdetails.size());
			


		}catch(Exception e) {
			logger.info("error on uploadIfsc::::::"+e);
		}
		
		
		return bankdetails;
	}
	
	@PostMapping("/saveAppRating")
	public ResponsePacket<Object> saveAppRating(Authentication authentication, @RequestBody AppRatingTable request){
		String customerId = null;
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomerId());
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			customerId = (String) authObj;
			appRatingRepository.save(request);
		}catch(Exception e) {
			logger.info("Error on saving the AppRating::::"+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),MonexoConstant.FAILED);
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
	}
}
