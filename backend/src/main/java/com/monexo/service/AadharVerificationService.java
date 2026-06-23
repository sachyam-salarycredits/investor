package com.monexo.service;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.AadharVerificationDetails;
import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.entity.UserDetails;
import com.monexo.repository.AadharVerificationRepository;
import com.monexo.repository.OfficeAddressRepository;
import com.monexo.repository.ResidenceAddressRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.FlyyRequest;
import com.monexo.response.AadharVerificationDetailsResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.serviceimpl.CommonService;
import com.monexo.utility.S3ServiceFile;

@Service
public class AadharVerificationService {
	@Autowired
	private AadharVerificationRepository aadharVerificationRepository;
	
	@Autowired
	private ResidenceAddressRepository residenceAddressRepository;

	@Autowired
	OfficeAddressRepository officeAddressRepository;
	
	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	S3ServiceFile s3Service;

	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;

	@Autowired
	private SalesforceService salesforceService;

	@Autowired
	private FlyyTriggerService flyyTriggerService;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private UpdateUserAddressService updateUserAddressService;

	private static final Logger logger = LogManager.getLogger(AadharVerificationService.class);

	public ResponsePacket<Object> saveAadharDetails(String customerId, String fullName, String dateOfBirth,
			String gender, String aadharCardNumber, String address,String ip, String lat, String lng, boolean facematch,
			String facematchScore, String livenessScore,MultipartFile profileImage, MultipartFile aadharfrontImage,
			MultipartFile aadharbackImage) throws ParseException, IOException {
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		
		if(dateOfBirth != null) {
			dateOfBirth = dateOfBirth.replace('-', '/');
		}
		
		logger.info("Request Param ::: customerId :"+customerId+", aadharCardNumber: "+aadharCardNumber+", livenessScore: "+livenessScore+", fullName: "+fullName+", dateOfBirth :"+dateOfBirth);
		UserDetails userdetails = userDetailRepository.findByCustomerId(customerId);
		if (userdetails == null) {
			return new ResponsePacket<Object>(null, "204", MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
		}

		logger.info("User Deetails :::"+userdetails);
		String dbAadharNumber = userdetails.getAadharNumber();
		if (dbAadharNumber == null)
			dbAadharNumber = "";
		if (aadharCardNumber == null)
			aadharCardNumber = "";

		logger.info("DBAadhar Number :"+dbAadharNumber);
		logger.info("UIAadhar Number :"+aadharCardNumber);
		logger.info(" Aaadhar  Equals :"+dbAadharNumber.equals(aadharCardNumber));
		
		logger.info("Request Param ::: customerId :"+customerId+", aadharCardNumber: "+aadharCardNumber+", livenessScore: "+livenessScore+", fullName: "+fullName+", dateOfBirth :"+dateOfBirth);
//		if (dbAadharNumber.equals(aadharCardNumber) && userdetails.getFullName().toLowerCase().contains(fullName.toLowerCase()) ) {
			if (dbAadharNumber.equals(aadharCardNumber)) {
			String str = facematchScore;
			boolean b = false;
			boolean flycheck = false;
			int facematchscore = Integer.parseInt(str);
			AadharVerificationDetails aadharVerificationByCustomerId = aadharVerificationRepository
					.getAadharVerificationDetailsByCustomerId(customerId);
			if (aadharVerificationByCustomerId == null) {
				aadharVerificationByCustomerId = new AadharVerificationDetails();
				b = true;
			}
			
			if (facematchscore >= 75) {
				aadharVerificationByCustomerId.setFacematch(true);
				flycheck = true;
			} else {
				aadharVerificationByCustomerId.setFacematch(false);
			}
				aadharVerificationByCustomerId.setCustomerId(customerId);
				aadharVerificationByCustomerId.setFullName(fullName);
				aadharVerificationByCustomerId.setDateOfBirth(dateOfBirth);
				aadharVerificationByCustomerId.setGender(gender);
				aadharVerificationByCustomerId.setAadharCardNumber(aadharCardNumber);
				aadharVerificationByCustomerId.setAddress(address);
				aadharVerificationByCustomerId.setLat(lat);
				aadharVerificationByCustomerId.setLng(lng);
				aadharVerificationByCustomerId.setFacematchScore(facematchScore);
				aadharVerificationByCustomerId.setIp(ip);
				aadharVerificationByCustomerId.setLivenessScore(livenessScore);

				String profileImageurlPath = customerId + "_" + profileImage.getOriginalFilename();

				String aadharfrontImageurlPath = customerId + "_" + aadharfrontImage.getOriginalFilename();
				String aadharbackImageurlPath = customerId + "_" + aadharbackImage.getOriginalFilename();

				String s3profileUrl = s3Service.s3FileUpload(bucket, "profileImage" + "/" + customerId, profileImage,
						profileImageurlPath);
				String s3aadharfrontUrl = s3Service.s3FileUpload(bucket, "aadharfrontImage" + "/" + customerId,
						aadharfrontImage, aadharfrontImageurlPath);
				String s3aadharbackUrl = s3Service.s3FileUpload(bucket, "aadharbackImage" + "/" + customerId,
						aadharbackImage, aadharbackImageurlPath);
				userDetailRepository.updateProfileUrl(customerId, s3profileUrl);
				aadharVerificationByCustomerId.setAadharfrontImageUrl(s3aadharfrontUrl);
				aadharVerificationByCustomerId.setAadharbackImageUrl(s3aadharbackUrl);
				aadharVerificationByCustomerId.setProfileImageUrl(s3profileUrl);
				UserDetails getcustomerid = userDetailRepository.findByCustomerId(customerId);
				
				try {
					ResidenceAddress resAdd = residenceAddressRepository.getResidenceAddressByCustomerId(customerId);
					logger.info("resAdd response:::::"+resAdd);
					OfficeAddress ofzAdd = officeAddressRepository.getOfficeAddressByCustomerId(customerId);
					logger.info("ofzAdd response:::::"+ofzAdd);
					
					if(resAdd != null && ofzAdd == null ) {
						if( (resAdd.getPincode() == null || resAdd.getPincode().trim().isEmpty()) &&
    						(resAdd.getFlatNo() == null || resAdd.getFlatNo().trim().isEmpty()) &&
    						(resAdd.getDoorNo() == null || resAdd.getDoorNo().trim().isEmpty()) ) {
							logger.info("Address update in e-kyc entered");
							resAdd.setFlatNo(address);
							updateUserAddressService.updateResidentAddress(resAdd);
						}
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					code = "204";
					msg = MonexoConstant.FAILED_TO_SAVE;
					logger.error("AadharVerificationService addressUpdate Error ::: " + e.getMessage(), e);
				}

				try {
						SalesForceResponsePacket sfResponse = salesforceService.pushAadharDetail(aadharVerificationByCustomerId);
						msg = sfResponse.getStatusMessage();
						code = sfResponse.getStatusCode();
						if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
								if (getcustomerid != null) {
									userDetailRepository.updateAdharnumber(customerId, aadharCardNumber);
								}
								AadharVerificationDetails verificationDetails = aadharVerificationRepository
										.save(aadharVerificationByCustomerId);
									data = verificationDetails;
									commonService.saveApiLogs("adharupload",customerId, true,"pass");
									logger.info("DB saved AadharVerificationDetails::  " );
							
									if (b && flycheck) {
										try {
											FlyyRequest flyyRequest = new FlyyRequest();
											flyyRequest.setExt_user_id(customerId);
											flyyRequest.setEvent_key("ekyc_completed");
											logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
											flyyTriggerService.flyyTrigger(flyyRequest);
										} catch (Exception e) {
											commonService.saveApiLogs("flyyerror in adhar upload",customerId, false,"in AdharUpload Error for Flyy" + e.getMessage());
											logger.error("Error for Flyy event trigger " + e.getMessage()+"  "+e);
										}
									}
							} else {
								commonService.saveApiLogs("adharupload",customerId, false,"SalesForceResponsePacket status code" + sfResponse.getStatusCode().toString()); 
								logger.info("Failed to save DB  AadharVerificationDetails::  ");
						}
				} catch (Exception e) {
					code = "204";
					msg = MonexoConstant.FAILED_TO_SAVE;
					logger.error("AadharVerificationService Error ::: " + e.getMessage(), e);
					}
			} else {
			code = "204";
			msg = "Your Adhar number does not match with your profile Adhar. Please update Adhar in profile to complete ekyc";
		}
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("Response" + response);
		return response;
	}

	// adhaar details
	public ResponsePacket<Object> getAadharDetails(String customerId) {
		AadharVerificationDetailsResponse findById = this.aadharVerificationRepository
				.getAadharVerificationDetailsByAadhar(customerId);
		ResponsePacket<Object> responceData = new ResponsePacket<Object>();
		if (findById != null) {
			responceData.setStatusCode(MonexoConstant.statusCode.get("200"));
			responceData.setData(findById);
			responceData.setMessage(MonexoConstant.DATA_SAVED);

		} else {
			responceData.setStatusCode(MonexoConstant.statusCode.get("204"));
			responceData.setMessage(MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);
		}
		return responceData;

	}
	
	public ResponsePacket<Object> setAadharKYC(String customerId) {
		
		logger.info("setAadharKYC started {}", customerId);
		
		//get userDetails by customerId if user not exist return message
		UserDetails user = userDetailRepository.findByCustomerId(customerId);
		
		if(user == null) {
			logger.info("setAadharKYC this user not exist {}", customerId);
			return new ResponsePacket<>(null, "400", MonexoConstant.INVALID_CUSTOMER_ID);
		}
		
		//Get AadharVerifiation details from DB by customerId if date exist then already E-kyc done otherwise set data from userdetails and save on DB
		AadharVerificationDetailsResponse dbAadharVerificationDetails = this.aadharVerificationRepository.getAadharVerificationDetailsByAadhar(customerId);
		
		if(dbAadharVerificationDetails !=null) {
			logger.info("This customer already have e-KYC ::{}", customerId);
			return new ResponsePacket<>(null, "400", MonexoConstant.ALREADY_E_KYC);
		}
			
		AadharVerificationDetails aadharVerification = new AadharVerificationDetails();
		
		aadharVerification.setAadharCardNumber(user.getAadharNumber());
		aadharVerification.setCustomerId(user.getCustomerId());
		aadharVerification.setFullName(user.getFullName());
		aadharVerification.setGender(user.getPanDetails().getGender());
		aadharVerification.setFacematch(true);
		aadharVerification.setFacematchScore("78");
		
		String dateOfBirth = user.getPanDetails().getDob();
		
		if(dateOfBirth != null) {
			
			try {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				Date date1 = sdf.parse(dateOfBirth);
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
				dateOfBirth = formatter.format(date1);
				aadharVerification.setDateOfBirth(dateOfBirth);
			}catch (Exception e) {
				logger.error("Error :: {} setAadharKYC DOB modify Error {} :: ", e.getMessage(), e);
				return new ResponsePacket<>(null, "400", MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
			}
		}			
		else {
			logger.error("setAadharKYC-> this user not have a DOB we set dommy DOB ");
			aadharVerification.setDateOfBirth("11/14/1999");
		}
		
		try {

			SalesForceResponsePacket sfResponse = salesforceService.pushAadharDetail(aadharVerification);
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
				//save data 
				aadharVerificationRepository.save(aadharVerification);
				logger.info("AadharVerification done for this user save data on DB {}", customerId);
			}else {
				logger.info("This customer not done e-KYC because salesforce not send 200 ::{}", customerId);
				return new ResponsePacket<>(null, "400", MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
			}
		}catch (Exception e) {
			logger.error("Error :: {} setAadharKYC Error {} :: ", e.getMessage(), e);
			logger.info("This customer not done e-KYC ::{}", customerId);
			return new ResponsePacket<>(null, "400", MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
		}
	
		return new ResponsePacket<>(null, "200", MonexoConstant.E_KYC_UPDATED+customerId);

	}

}
