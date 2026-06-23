package com.monexo.serviceimpl;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.amazonaws.services.cloudfront.model.Method;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.ApiLogs;
import com.monexo.entity.AppVersion;
import com.monexo.entity.FlyVideoEntity;
import com.monexo.marketplace.request.MarketLoanCheckOutRequest;
import com.monexo.marketplace.request.RedimptionLoanUpdateRequest;
import com.monexo.marketplace.request.SecondaryMarketLoanCheckOutRequest;
import com.monexo.repository.ApiLogsRepository;
import com.monexo.repository.AppVersionRepository;
import com.monexo.repository.FlyVideoRepository;
import com.monexo.repository.OrderDetailsRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.SFAutoInvestment;
import com.monexo.request.TartanAuthRequest;
import com.monexo.request.Withdrawal;
import com.monexo.response.CashfreeAuthorizeDTO;
import com.monexo.response.CashfreeAuthorizeResponse;
import com.monexo.response.CashfreeBankverifyResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.SalesForceTokenResponse;
import com.monexo.response.TartanAuthResponse;
import com.utility.HeaderComponent;

@Service
public class CommonService {

	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private AppVersionRepository appVersionRepository;
	@Autowired
	private OrderDetailsRepository orderDetailsRepository; 

	private static final Logger logger = LogManager.getLogger(CommonService.class);

//	@Value("${salesforce.token.username}")
//	protected String userName;

	@Value("${salesforce.token.refresh_token}")
	protected String refresh_token;

	@Value("${salesforce.token.grant_type}")
	protected String grant_type;

	@Value("${salesforce.token.client_id}")
	protected String client_id;

	@Value("${salesforce.token.client_secret}")
	protected String client_secret;
	
	@Value("${salesforce.apiurl.statement}")
	protected String statementUrl;
	
	@Value("${salesforce.token.grant_password_type}")
	protected String grant_password_type;
	
	@Value("${salesforce.token.username}")
	protected String username;
	
	@Value("${salesforce.token.password}")
	protected String password;
	
	@Value("${salesforce.token.client_id_password}")
	protected String client_id_password;
	
	@Value("${salesforce.token.client_secret_password}")
	protected String client_secret_password;
	
	
	/* Primary and secondary marcket */
	@Value("${salesforce.apiurl.get_fundTrasfer_data}")
	protected String getFundTrasferData;

	@Value("${salesforce.apiurl.get_SecondaryMarketplace_data}")
	protected String getSecondaryMarketplace;

	@Value("${salesforce.apiurl.primary_market_loan_detail}")
	protected String primaryMarketLoanDetail;

	@Value("${salesforce.apiurl.market_loan_checkOut}")
	protected String marketLoanCheckOut;

	@Value("${salesforce.apiurl.redimption_loan_amount}")
	protected String redimptionLoanAmountUrl;

	@Value("${salesforce.apiurl.secondery_marketplace_endpoint}")
	protected String secondMarketPlace;

	@Value("${salesforce.apiurl.secondary_market_loan}")
	protected String secondaryMarketLoan;

	@Value("${salesforce.apiurl.rest_secondary_market_placeDetails}")
	protected String RestSecondaryMarketPlaceDetails;

	@Value("${salesforce.apiurl.primary_market_loan}")
	protected String getPrimaryMarketData;

	@Value("${salesforce.apiurl.update_Redimpition_endpoint}")
	protected String redimptionLoanUpdate;
	
	@Value("${app.feign.config.sf-token-url}")
	protected String sfTokenUrl;
	
	@Value("${cashfree.verify.clientId}")
	protected String clientId;
	
	@Value("${cashfree.verify.clientsecret}")
	protected String clientSecret;
	
	@Value("${cashfree.authorize}")
	protected String authorize_api;
	
	@Value("${tartan.api-key}")
	private String apiKey;
	
	@Value("${tartan.auth-url}")
	private String authUrl;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	ApiLogsRepository apiLogsRepository;
	
	@Value("${spring.profiles.active}")
	private String profile;
	
	@Autowired
	private FlyVideoRepository flyVideoRepository;
	
	public String getSalesfToken() {
		
		String url = sfTokenUrl+"?grant_type="+grant_type+"&client_id="+client_id+"&client_secret="+client_secret+"&refresh_token="+refresh_token;
		
		//String url = sfTokenUrl+"?grant_type="+grant_type+"&client_id="+"3MVG9qZBLe2KqPrh3xJgFqmsI.piz8kzzLcsEx7qgFmQajrPtNGz4DXHFkALYvkIuVz1wy4b5YBFuSyBX05Xo"+"&client_secret="+"BA12D9B88A1BFBF754476F6C7B21A9A12A57576643C3F4D3C92F877C554E0F9A"+"&refresh_token="+"5Aep861dzESXQwmerzEV.KoWCfpL99aAJp9lluBHwncL0FyHZ85fNujArWnPyVV4f.sZ3BiTCQ3LJi38Py65mlx";
		logger.info("SF Token Reqeust URL ::: "+url);
		String response_str = restTemplate.exchange(url, HttpMethod.POST, null, String.class).getBody();
		SalesForceTokenResponse response = new Gson().fromJson(response_str, SalesForceTokenResponse.class);
		logger.info("SF Token Response ::: "+response);
		return response.getAccess_token();
	}
	
	public Object getAuthCustomerId(Authentication authentication, String userParamCid) {
		try {
			logger.info("authentication :: " + authentication + "UserParamCustomerId : " + userParamCid);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			logger.info(" User Name(Mobile) " + mobile);
			List<String> authCidList = userDetailRepository.getCustomerListByPhonenumber(mobile);
			for (String authCid : authCidList) {
				logger.info(" Mobile : " + mobile + ", Auth CustomerId :  " + authCid + ", UserParamCustomerId : "
						+ userParamCid);
				if (userParamCid.trim().equals(authCid)) {
					return authCid;
				}
			}
			logger.info(
					" Mobile : " + mobile + ", Auth CustomerId :  " + null + ", UserParamCustomerId : " + userParamCid);
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		} catch (Exception e) {
			logger.info(" catch :: authentication : " + authentication + ", Auth CustomerId :  " + null
					+ ", UserParamCustomerId : " + userParamCid + " :::: " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}

	public Object getAuthMobile(Authentication authentication, String userParamMobile) {
		try {
			logger.info("authentication :: " + authentication + "userParamMobile : " + userParamMobile);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			logger.info(" User Name(Mobile) " + mobile + "   userParamMobile" + userParamMobile);
			if (userParamMobile.equals(mobile)) {
				return mobile;
			}
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		} catch (Exception e) {
			logger.info(" catch :: authentication : " + authentication + ", UserParamCustomerId : " + userParamMobile
					+ " :: " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}

	public Object getAuthCustomerIdOfmarketLoanCheckOutRequestList(Authentication authentication,
			List<MarketLoanCheckOutRequest> requestList) {
		try {
			logger.info("authentication :: " + authentication + "MarketLoanCheckOutRequest List : " + requestList);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			List<String> authCidList = userDetailRepository.getCustomerListByPhonenumber(mobile);
			for (MarketLoanCheckOutRequest obj : requestList) {
				boolean cidExist = false;
				for (String authCid : authCidList) {
					if (obj.getCustomerId().equals(authCid)) {
						cidExist = true;
						break;
					}
				}
				if (!cidExist)
					return new ResponsePacket<Object>(null, "401", "Unauthorized");
			}

			return null;
		} catch (Exception e) {
			logger.info(" catch :: authentication MarketLoanCheckOutRequest List: " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}

	public Object getAuthCustomerIdOfSecondaryMarketLoanCheckOutList(Authentication authentication,
			List<SecondaryMarketLoanCheckOutRequest> requestList) {
		try {
			logger.info("authentication :: " + authentication + "SecondaryMarketLoanCheckOut List : " + requestList);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			List<String> authCidList = userDetailRepository.getCustomerListByPhonenumber(mobile);
			for (SecondaryMarketLoanCheckOutRequest obj : requestList) {
				boolean cidExist = false;
				for (String authCid : authCidList) {
					if (obj.getCustomerId().equals(authCid)) {
						cidExist = true;
						break;
					}
				}
				if (!cidExist)
					return new ResponsePacket<Object>(null, "401", "Unauthorized");
			}

			return null;
		} catch (Exception e) {
			logger.info(" catch :: authentication SecondaryMarketLoanCheckOut List: " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}

	public Object getAuthCustomerIdOfRedimptionList(Authentication authentication,
			List<RedimptionLoanUpdateRequest> redimptionList) {
		try {
			logger.info("authentication :: " + authentication + "redimptionList : " + redimptionList);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			List<String> authCidList = userDetailRepository.getCustomerListByPhonenumber(mobile);
			for (RedimptionLoanUpdateRequest redimption : redimptionList) {
				boolean cidExist = false;
				for (String authCid : authCidList) {
					if (redimption.getCustomerId().equals(authCid)) {
						cidExist = true;
						break;
					}
				}
				if (!cidExist)
					return new ResponsePacket<Object>(null, "401", "Unauthorized");
			}

			return null;
		} catch (Exception e) {
			logger.info(" catch :: authentication redimptionList : " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}

	public Object getAuthCustomerIdWithdrawalList(Authentication authentication,
			List<Withdrawal> requestList) {
		try {
			logger.info("authentication :: " + authentication + "withdrawal List : " + requestList);
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String mobile = userDetails.getUsername();
			List<String> authCidList = userDetailRepository.getCustomerListByPhonenumber(mobile);
			for (Withdrawal obj : requestList) {
				boolean cidExist = false;
				for (String authCid : authCidList) {
					if (obj.getCustomerId().equals(authCid)) {
						cidExist = true;
						break;
					}
				}
				if (!cidExist)
					return new ResponsePacket<Object>(null, "401", "Unauthorized");
			}

			return null;
		} catch (Exception e) {
			logger.info(" catch :: authentication withdrawal List: " + e.getLocalizedMessage());
			return new ResponsePacket<Object>(null, "401", "Unauthorized");
		}
	}
	public LocalDate convertToLocalDate(Date input) {
		LocalDate date = input.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		return date;
	}

	/* Private variable declaration */
	private static final String SECRET_KEY = "36817ca515944e44a0387ec1ef64bfe8";
	private static final String SALTVALUE = "MonexoEncDec2022";

	/* Encryption Method */
	public String encrypt(String strToEncrypt) {
		try {
			/* Declare a byte array. */
			byte[] iv = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
			IvParameterSpec ivspec = new IvParameterSpec(iv);
			/* Create factory for secret keys. */
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			/* PBEKeySpec class implements KeySpec interface. */
			KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALTVALUE.getBytes(), 65536, 256);
			SecretKey tmp = factory.generateSecret(spec);
			SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec);
			/* Retruns encrypted value. */
			return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
		} catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException
				| InvalidKeySpecException | BadPaddingException | IllegalBlockSizeException
				| NoSuchPaddingException e) {
			System.out.println("Error occured during encryption: " + e.toString());
		}
		return null;
	}

	/* Decryption Method */
	public String decrypt(String strToDecrypt) {
		try {
			/* Declare a byte array. */
			byte[] iv = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
			IvParameterSpec ivspec = new IvParameterSpec(iv);
			/* Create factory for secret keys. */
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			/* PBEKeySpec class implements KeySpec interface. */
			KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALTVALUE.getBytes(), 65536, 256);
			SecretKey tmp = factory.generateSecret(spec);
			SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec);
			/* Retruns decrypted value. */
			return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
		} catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException
				| InvalidKeySpecException | BadPaddingException | IllegalBlockSizeException
				| NoSuchPaddingException e) {
			System.out.println("Error occured during decryption: " + e.toString());
		}
		return null;
	}
	public String getBase64UIDemandForEnc(Object obj){
		String first = UUID.randomUUID().toString().replaceAll("-", "/").substring(0,10);
		String last = UUID.randomUUID().toString().replaceAll("-", "=/").substring(0,10);
		String base64 = Base64.getEncoder().encodeToString(new Gson().toJson(obj).getBytes());
		base64 = first+base64+last;
		return base64;
	}
	public String getBase64UIDemandForDec(String obj){
		String obj1 = obj.substring(10,obj.length()-10);
		byte[] decodedBytes = Base64.getDecoder().decode(obj1);
		return new String(decodedBytes);
		
	}
	
	public ResponsePacket<Object> appVersion(String appType) {
		try {
			List<AppVersion> versionList = appVersionRepository.getAppVer(appType);
			logger.info("API Version :: "+versionList);
			String callSupport = null;
			String os = null;
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("androidForceUpdate",null);
			map.put("iosForceUpdate",null);
			for (AppVersion appVersion : versionList) {
				callSupport = appVersion.getCallSupport();
				os =appVersion.getOs();
				map.put(appVersion.getOs(), appVersion.getAppVersion());
				if(os.equalsIgnoreCase("ios")) {
					map.put("iosForceUpdate",appVersion.isForceUpdate());
				}else {
					map.put("androidForceUpdate",appVersion.isForceUpdate());
				}
			}
			map.put("callSupport", callSupport);
			return new ResponsePacket<Object>(map, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("error on appversion api::::::"+e.getMessage());
			return null;
		}
	}
	//This method calculate hours between two dates
	public long getHoursBetweenDates(Date startDate, Date endDate) {
		
		try {
			long diff = endDate.getTime() - startDate.getTime();
			return diff / (60 * 60 * 1000);
		}catch (Exception e) {
			logger.error("Error :: GetHoursBeteenDates method {}",e.getMessage());
			return 0;
		}
	}

	public void saveApiLogs(String apitype,String cid, boolean result,String cause) {
		ApiLogs apiLogs = new ApiLogs();
		apiLogs.setApiType(apitype);
		apiLogs.setCustomerId(cid);
		apiLogs.setResult(result);
		apiLogs.setCause(cause);
		this.apiLogsRepository.save(apiLogs);
	}
	
	public String getProfileImageUrlByCid(String cid) {
		return userDetailRepository.getProfileImageUrlByCid(cid);
	}
	
	public String getLinkStatus(String customerId) {
		String linkStatus = null;
		linkStatus = orderDetailsRepository.findLinkStatusByCustomerId(customerId);
		return linkStatus;
	}
	public String getSalesfTokenByPassword() {
		
		String url = sfTokenUrl+"?grant_type="+grant_password_type+"&username="+username+"&password="+password+"&client_id="+client_id_password+"&client_secret="+client_secret_password;	
		//this is for testing UAT we will remove
		logger.info("SF Token Reqeust URL ::: "+url);
		String response_str = restTemplate.exchange(url, HttpMethod.POST, null, String.class).getBody();
		SalesForceTokenResponse response = new Gson().fromJson(response_str, SalesForceTokenResponse.class);
		logger.info("SF Token Response ::: "+response);
		return response.getAccess_token();
	}
	
	public String getCashfreeAuthToken() {
		String bearer_token = null;
		try{
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.add("x-client-id", clientId);
			headers.add("x-client-secret", clientSecret);
			
			HttpEntity<String> entity = new HttpEntity<String>(headers);
			String response_str = restTemplate.exchange(authorize_api, HttpMethod.POST, entity, String.class).getBody();
			logger.info("authorize api response String:::::::"+response_str);
			CashfreeAuthorizeResponse response = new Gson().fromJson(response_str,  CashfreeAuthorizeResponse.class);
			logger.info("authorize api response class:::::::"+response);
			if(response != null && response.getSubCode() == 200)
				bearer_token = response.getData().getToken();
		}catch(Exception e){
			logger.info("cashfree auth token error::::"+e, e.getMessage());
		}
		return bearer_token;
	}
	
	public FlyVideoEntity getflyUrl(String cid) {
		return flyVideoRepository.getflyUrl(cid);
	}

	//for paymentKey generation
	public String generateRandomString(int n) {

		String randString = null;

		byte[] array = new byte[256];
		new Random().nextBytes(array);
		String randomString = new String(array, Charset.forName("UTF-8"));

		StringBuffer r = new StringBuffer();
		for (int k = 0; k < randomString.length(); k++) {
			char ch = randomString.charAt(k);
			if (((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9')) && (n > 0)) {
				r.append(ch);
				n--;
			}
		}
		randString = r.toString();
		return randString;
	}
	
	public int[] toIntArr(String request) {
		try{
			String[] toStr = request.split(",");
			int[] intArr = Arrays.stream(toStr).mapToInt(Integer::parseInt).toArray();
			return intArr;
		}catch(Exception e){
			logger.info("toIntArr ERROR:::",e);
			return null;
		}
		
	}

	public int[] monthsToYear(int[] request,int size){
		try{
			int[] yearArr = new int[size];
			for(int a =0;a<size;a++) {
				yearArr[a] = request[a]/12;
			}
			return yearArr;
		}catch(Exception e){
			logger.info("monthsToYear ERROR:::",e);
			return null;
		}
	}
	
	public String getTartanAuthToken(TartanAuthRequest request) {
		
		HttpHeaders headers =new HttpHeaders();
		headers.add("x-api-key", apiKey);
		HttpEntity<TartanAuthRequest> entity = new HttpEntity<TartanAuthRequest>(request, headers);
		TartanAuthResponse response = restTemplate.exchange(authUrl, HttpMethod.POST, entity, TartanAuthResponse.class).getBody();
		logger.info("TARTAN token response:::::::"+response);
		return response.getToken();
	}
}
