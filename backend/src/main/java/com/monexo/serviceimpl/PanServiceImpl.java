package com.monexo.serviceimpl;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.PanDetails;
import com.monexo.exception.InvalidRequestException;
import com.monexo.proxy.KarzaClient;
import com.monexo.repository.PanRepository;
import com.monexo.request.KarzaRequest;
import com.monexo.request.SFAutoInvestment;
import com.monexo.request.TartanAPIRequest;
import com.monexo.request.TartanAuthRequest;
import com.monexo.request.TartanData;
import com.monexo.request.ValidatePanRequest;
import com.monexo.response.Address;
import com.monexo.response.KarzaResponse;
import com.monexo.response.HvPanResponse;
import com.monexo.response.ProfileMatch;
import com.monexo.response.ResponsePacket;
import com.monexo.response.Result;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.TartanAPIResponse;
import com.monexo.response.TartanResponse;
import com.monexo.service.PanService;

@Service
public class PanServiceImpl implements PanService {
	private static final Logger logger = LogManager.getLogger(PanServiceImpl.class);

	@Autowired
	private KarzaClient client;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Value("${app.feign.config.hyperverge-pan-url}")
	private String hv_pan_url;

	@Value("${karza.key}")
	private String key;
	
	@Value("${serverDown.mail.to}")
	private String to;
	
	@Value("${tartan.url}")
	private String url;
	
	@Value("${tartan.api-key}")
	private String apiKey;
	
	@Value("${tartan.username}")
	private String userName;
	
	@Value("${tartan.password}")
	private String password;
	@Autowired
	private PanRepository repository;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired
	private CommonService commonService;

	@Override
	public ResponsePacket<PanDetails> getPanDetails(ValidatePanRequest panRequest)
			throws InvalidRequestException, Exception {
		

		KarzaRequest request = new KarzaRequest();

		if (null != panRequest) {
			logger.info("Pan Request :: "+panRequest);
			if (null != panRequest.getPan()) {
				request.setPan(panRequest.getPan());
			} else {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.INVALID_PAN_ENTER);
			}

			request.setConsent("Y");
			request.setGetContactDetails("Y");
			if(panRequest.getDob().contains("/"))
			{
				panRequest.setDob(panRequest.getDob().replaceAll("/", "-"));
			}
			if (null != panRequest.getDob() && validate(panRequest.getDob())) {
				DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				String dob = LocalDate.parse(panRequest.getDob(), inputFormat).format(outputFormat);
				request.setDob(dob);
			} else {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.INVALID_DOB_ENTER);
			}
		}

		long startTime = System.currentTimeMillis();
		KarzaResponse response = null;
		PanDetails dbPandetails = repository.getPanDetailsByPanNumber(panRequest.getPan());

		

		try {
			if (dbPandetails !=null && dbPandetails.getDob() == null) {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.IS_NULL);
			}
			if(dbPandetails !=null) {
				DateFormat formatter = new SimpleDateFormat("dd-mm-yyyy");
				String strDate = formatter.format(new SimpleDateFormat("yyyy-mm-dd").parse(dbPandetails.getDob()));
				String date = panRequest.getDob();
				
				if (!date.equals(strDate)) {
					logger.info("Pan Details Already exist and enter dob and Db Dob not matched ::::: DB DOB = "+strDate+" , Enter DOB"+date);
					return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
							MonexoConstant.INVALID_DOB_ENTER);

				}
			}
			

			if (dbPandetails == null) {
				response = this.client.validatePan(key, request);
				response.getResult().setIsKarza(true);
			}else {
				logger.info("Pan Details Already Exit in db and user has try again hit pandetails api");
				return new ResponsePacket<PanDetails>(dbPandetails, MonexoConstant.statusCode.get("200"),
						MonexoConstant.SUCCESS);
			}
			long endTime = System.currentTimeMillis();
			logger.info("Karza Response Time: " + (endTime - startTime));
			logger.info("Karza Response "+response);
			if (null != response && response.getStatusCode().equalsIgnoreCase("101")) {
				Result result = response.getResult();
				if (null != result) {
					List<ProfileMatch> profileMatch = result.getProfileMatch();
					if (null != profileMatch && !profileMatch.isEmpty()) {
						String param = null;
						Double matchScore = null;
						for (ProfileMatch pf : profileMatch) {
						if (pf.getParameter().equalsIgnoreCase("dob")) {
								param=pf.getParameter();
								matchScore=pf.getMatchScore();
								}
					}
							if (param.equalsIgnoreCase("dob")
									&& matchScore.equals(Double.valueOf(1.0))) {

								/* 18 Pluse code write here ---------Start----------- */
								if(!TextUtils.isEmpty(result.getGender())) {
									logger.info("This pan detais is Organization related ::::");
									DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
									DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
									String dob = LocalDate.parse(panRequest.getDob(), inputFormat).format(outputFormat);
									SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
									Date startdate = format1.parse(dob);
									Period age = Period.between(convertToLocalDate(startdate), convertToLocalDate(new Date()));
									int totalMonth = age.getMonths() + (MonexoConstant._1YearMonth * age.getYears());
									logger.info("This pan detais is Person related ::::Year = "+age.getYears()+"  Month = "+age.getMonths());
									if(totalMonth < MonexoConstant._18Plus) {
										return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant._18_PLUS_MSG);
									}	
								}
								/* 18 Pluse code write here ---------End----------- */
								return new ResponsePacket<PanDetails>(saveDetailstoDb(result,panRequest),
										MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
							} else {
								return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
										MonexoConstant.INVALID_DOB_ENTER);
							}

//						}
					}

				}
			} else if(null != response && response.getStatusCode().equalsIgnoreCase("102")){
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.PAN_RECHECK_INOFRMATION);
			}else {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.PAN_SERVICE_DOWN);
			}
		} catch (Exception e) {
			logger.error("Error "+e.getMessage(),e);
			String msg = null;
			if(e.getMessage().contains("Source Unavailable")||e.getMessage().contains("Gateway Timed Out") || e.getMessage().contains("UNAVAILABLE")) {
				msg = MonexoConstant.PAN_SERVICE_DOWN;
				
				try {
					
					Map<String, Object> templateObject = new HashMap<>();
					
					if(e.getMessage().contains("Source Unavailable")||e.getMessage().contains("Gateway Timed Out") || e.getMessage().contains("UNAVAILABLE") || e.getMessage().contains("Insufficient Credits") || e.getMessage().contains("Unauthorized Access")) {
						
						String message = "Karza service is down. Please connect with karza.";
						templateObject.put("customerName", dbPandetails.getFullName());
						templateObject.put("message", message);
						String[] toArr = to.split(",");
						emailServiceImpl.sendServerDownMail(templateObject,toArr);
					}
				}
				
				catch (Exception ex) {
					logger.error("Error while sending mail " + ex.getMessage(), ex);
				}				
				
			}
			
			else if(e.getMessage().contains("Bad Request")){
				msg = MonexoConstant.PAN_VALID_DETAILS;
			}else if(e.getMessage().contains("Internal Server Error") || e.getMessage().contains("Endpoint Request Timed Out")){
				msg = MonexoConstant.FAILED;
			}
			else {
				msg = MonexoConstant.FAILED;
			}
			try {
				HvPanResponse hvresponse=null;
				HttpEntity<KarzaRequest> entity = new HttpEntity<KarzaRequest>(request);
				String response_str = restTemplate
						.exchange(hv_pan_url, HttpMethod.POST, entity, String.class).getBody();
				logger.info("response_str :::: "+response_str);
				hvresponse = new Gson().fromJson(response_str, HvPanResponse.class);
				hvresponse.getResult().setIsKarza(false);
				 logger.info("hyperverge Response "+hvresponse);
				 Result result = hvresponse.getResult();
				 if (hvresponse.getStatus().equalsIgnoreCase("200") && null != result) {
						return new ResponsePacket<PanDetails>(saveDetailstoDb(result,panRequest),
								MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
					}else {
						return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
								MonexoConstant.PAN_SERVICE_DOWN);
					}
					
			
			
		}catch(Exception ep) {
			logger.error("Error while getting response from hyperverge" + ep.getMessage(), ep);
		}
			
			return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
					msg);
		}
		return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
				MonexoConstant.FAILED);

	}

	public ResponsePacket<PanDetails> tartanPanVerify(ValidatePanRequest tartanRequest)//ValidatePanRequest request
			throws InvalidRequestException, Exception {
		TartanAPIRequest apiRequest = new TartanAPIRequest();
		TartanData data = new TartanData();
		TartanAuthRequest authRequest = new TartanAuthRequest();
		TartanAPIResponse tartanAPIResponse = new TartanAPIResponse();
		TartanResponse res = new TartanResponse();
		
		if (null != tartanRequest) {
			logger.info("Pan Request :: "+tartanRequest);
			if (null != tartanRequest.getPan()) {
				data.setPanNumber(tartanRequest.getPan());
			} else {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
						MonexoConstant.INVALID_PAN_ENTER);
			}

			apiRequest.setCategory(MonexoConstant.TARTAN_CATEGORY);
			apiRequest.setType(MonexoConstant.TARTAN_TYPE);
			apiRequest.setApplicationId(MonexoConstant.TARTAN_APPLICATION_ID);
			apiRequest.setData(data);
			logger.info("TARTAN api request::::::"+apiRequest);
			if(tartanRequest.getDob().contains("/"))
			{
				tartanRequest.setDob(tartanRequest.getDob().replaceAll("/", "-"));
			}
			if (null == tartanRequest.getDob() || !( validate(tartanRequest.getDob() )) ) {
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.INVALID_DOB_ENTER);
			}
		}
		PanDetails dbPandetails = repository.getPanDetailsByPanNumber(tartanRequest.getPan());
		
			try {
				if (dbPandetails !=null && dbPandetails.getDob() == null) {
					return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.IS_NULL);
				}
				
				String date = tartanRequest.getDob();
				if(dbPandetails !=null) {
					DateFormat formatter = new SimpleDateFormat("dd-mm-yyyy");
					String strDate = formatter.format(new SimpleDateFormat("yyyy-mm-dd").parse(dbPandetails.getDob()));
					if (!date.equals(strDate)) {
						logger.info("Pan Details Already exist and enter dob and Db Dob not matched ::::: DB DOB = "+strDate+" , Enter DOB"+date);
						return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
								MonexoConstant.INVALID_DOB_ENTER);

					}
				}if (dbPandetails == null) {
					authRequest.setUsername(userName);
					authRequest.setPassword(password);
					HttpHeaders headers =new HttpHeaders();
					headers.setBearerAuth(commonService.getTartanAuthToken(authRequest));
					headers.add("x-api-key", apiKey);
					logger.info("TARTAN headers:::::::"+headers);
					
					HttpEntity<TartanAPIRequest> entity = new HttpEntity<TartanAPIRequest>(apiRequest, headers);
					
					String response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody();
					logger.info("TARTAN resposne:::::::::::"+response);
					
					tartanAPIResponse = new Gson().fromJson(response, TartanAPIResponse.class);
					logger.info("TARTAN API reponse :::::"+tartanAPIResponse);
				}else {
					logger.info("Pan Details Already Exist in db");
					return new ResponsePacket<PanDetails>(dbPandetails, MonexoConstant.statusCode.get("200"),
							MonexoConstant.SUCCESS);
				}
				res = tartanAPIResponse.getResponse();
				if(res != null) {
					if(res.getCode() == 200) {
						logger.info("Tartan verified the PAN");
						res.setDob(res.getDob().replaceAll("/", "-"));
						DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
						DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						String dob = LocalDate.parse(res.getDob(), inputFormat).format(outputFormat);
						//to check request dob and response Dob is equal
						String resDOB = res.getDob();
						if(!date.equalsIgnoreCase(resDOB)) {
							logger.info("entered dob and TARTAN RES Dob not matched ::::: res DOB = "+resDOB+" , Entered DOB"+date);
							return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
								MonexoConstant.INVALID_DOB_ENTER);
						}
					
						if(!TextUtils.isEmpty(res.getGender())) {
							SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
							Date startdate = format1.parse(dob);
							Period age = Period.between(convertToLocalDate(startdate), convertToLocalDate(new Date()));
							int totalMonth = age.getMonths() + (MonexoConstant._1YearMonth * age.getYears());
							logger.info("This pan detais is Person related ::::Year = "+age.getYears()+"  Month = "+age.getMonths());
							if(totalMonth < MonexoConstant._18Plus) {
								return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"), MonexoConstant._18_PLUS_MSG);
							}
						}else {
							logger.info("This pan details is Organization related ::::");
						}
						PanDetails details = new PanDetails();
						
						details.setPan(res.getPan());
						details.setFirstName(res.getFirstName());
						details.setMiddleName(res.getMiddleName());
						details.setLastName(res.getLastName());
						details.setFullName(res.getName());
						if(res.getGender() != null &&res.getGender().equalsIgnoreCase("M"))
							details.setGender("male");
						else if(res.getGender() != null &&res.getGender().equalsIgnoreCase("F"))
							details.setGender("female");
						
						details.setAadharLinked(res.isAadhaarSeedingStatus());
						details.setDob(dob);
						details.setMobile(res.getMobile_no());
						details.setEmail(res.getEmail());
						details.setIsKarza(true);
						details.setIsRegistered(false);
						details.setTypeOfHolder(res.getTypeOfHolder());
						
						details.setLocality(res.getAddress());
						
						details.setPinCode(res.getPincode());
						details.setCity(res.getCity());
						details.setState(res.getState());
						details.setCountry(res.getCountry());
						
						logger.info("DB saved Pandetails ::::  "+details);
						this.repository.save(details);
						return new ResponsePacket<PanDetails>(details, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
					}else if(res.getCode() == 400){
						return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.INVALID_PAN);
					}
			}
			}catch(Exception e) {
				logger.info("Error while TARTAN pan verification ::::::::message{},  Error{} ",e.getMessage(), e);
				String errMsg = MonexoConstant.PAN_VERIFICATION_FAILED;
				if(e.getMessage().contains("Invalid request")) {
					errMsg = MonexoConstant.PAN_RECHECK_INOFRMATION;
					logger.info(errMsg);
					return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),errMsg);
				}else if(e.getMessage().contains("Source Unavailable")||e.getMessage().contains("Gateway Timed Out") || e.getMessage().contains("UNAVAILABLE") 
						|| e.getMessage().contains("Tartan credit quota exhausted exception") ){
					String subMsg = "Tartan service is down. Please connect with Tartan.";
					
						try {
							Map<String, Object> templateObject = new HashMap<>();
								templateObject.put("customerName", null);
								templateObject.put("message", subMsg);
								String[] toArr = to.split(",");
								emailServiceImpl.sendServerDownMail(templateObject,toArr);
						}catch (Exception ex) {
							logger.error("Error while sending mail " + ex.getMessage(), ex);
						}				
						
				}
				try {
					ResponsePacket<PanDetails> karzaRes = getPanDetails(tartanRequest);
					return karzaRes;
				}catch(Exception ex) {
					logger.info("Error while getting response from Karza"+ex.getMessage(),ex);
				}
				return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),errMsg);
			}
			return new ResponsePacket<PanDetails>(null, MonexoConstant.statusCode.get("400"),
					MonexoConstant.PAN_VERIFICATION_FAILED);
	}

	private PanDetails saveDetailstoDb(Result result,ValidatePanRequest panRequest) {
		PanDetails details = new PanDetails();
		if(null == result.getPan() || result.getPan().isEmpty())
			details.setPan(panRequest.getPan());
		else
			details.setPan(result.getPan());
		
		details.setFirstName(result.getFirstName());
		details.setMiddleName(result.getMiddleName());
		details.setLastName(result.getLastName());
		
		if(null == result.getName() || result.getName().isEmpty())
			details.setFullName(result.getFirstName()+" "+result.getLastName());
		else
			details.setFullName(result.getName());
		
		details.setGender(result.getGender());
		details.setAadharLinked(result.getAadhaarLinked());
		if(null == result.getDob() || result.getDob().isEmpty() ) {
		//hyperverge doesnt give dob,so get dob from panrequest
		DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		String dob = LocalDate.parse(panRequest.getDob(), inputFormat).format(outputFormat);
		details.setDob(dob);//result.getDob() 
		}else {
			details.setDob(result.getDob());
		}
		details.setMobile(result.getMobileNo());
		details.setEmail(result.getEmailId());
		details.setIsKarza(result.getIsKarza());
		details.setIsRegistered(false);

		Address address = result.getAddress();
		if (null != address) {
			details.setBuildingName(address.getBuildingName());
			details.setLocality(address.getLocality());
			details.setStreetName(address.getStreetName());
			details.setPinCode(address.getPinCode());
			details.setCity(address.getCity());
			details.setState(address.getState());
			details.setCountry(address.getCountry());
		}

		logger.info("DB saved Pandetails ::::  "+details);
		this.repository.save(details);
		return details;

	}

	private boolean validate(String dob) {
		DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		try {
			LocalDate.parse(dob, inputFormat);
		} catch (DateTimeParseException e) {
			return false;
		}
		return true;
	}
	private LocalDate convertToLocalDate(Date input) {
		LocalDate date = input.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		return date;
	}
}
