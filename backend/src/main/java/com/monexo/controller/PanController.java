package com.monexo.controller;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.PanDetails;
import com.monexo.request.ValidatePanRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.service.AadharVerificationService;

@RestController
public class PanController extends BaseController  {
	

	@Autowired
	private AadharVerificationService aadharVerificationService;
	private static final Logger logger = LogManager.getLogger(PanController.class);


	
	@PostMapping(path = "/karzaPandetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<PanDetails> getPanDetails( @RequestBody @Valid ValidatePanRequest request) throws Exception {
		try {
			logger.info("pandetails requstPacket : "+request);
			ResponsePacket<PanDetails> response = this.panService.getPanDetails(request);
			logger.info("pandetails response : "+response);
			return response;
		} catch (Exception e) {
			logger.error( "PanController Error ::: "+e.getMessage(),e);
			return new ResponsePacket<PanDetails>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_GET_DETAILS);
		}

	}

	@SuppressWarnings("unchecked")
	@PostMapping("/aadharupload")
	public ResponsePacket<Object> saveAadhardetails(Authentication authentication,@RequestParam("customerId") @NotBlank String customerId,
			@RequestParam("fullName") @NotBlank String fullName,
			@RequestParam("dateOfBirth") @NotBlank String dateOfBirth, @RequestParam("gender") @NotBlank String gender,
			@RequestParam("aadharCardNumber") @NotBlank String aadharCardNumber,
			@RequestParam("address") @NotBlank String address,
			@RequestParam("ip")  String ip,@RequestParam("livenessScore")  String livenessScore,@RequestParam("lat") String lat, @RequestParam("lng") String lng, @RequestParam("facematch") @NotBlank boolean facematch,
			@RequestParam("facematchScore") @NotBlank String facematchScore,
			@RequestParam("profileImage") MultipartFile profileImage,
			@RequestParam("aadharfrontImage") MultipartFile aadharfrontImage,
			@RequestParam("aadharbackImage") MultipartFile aadharbackImage) throws Exception {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			ResponsePacket<Object> response = this.aadharVerificationService.saveAadharDetails(customerId, fullName, dateOfBirth, gender,
					aadharCardNumber, address, ip,lat, lng, facematch, facematchScore,livenessScore, profileImage, aadharfrontImage,
					aadharbackImage);
			///.this ResponsePacket<Object>(saveAadharDetails, MonexoConstant.statusCode.get("200"), MonexoConstant.DATA_SAVED);
		logger.info("Aadhar Response : "+response);
		return response;
		} catch (Exception e) {
			logger.error( "saveAadhardetails Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_SAVE);
		}
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getAadharDetails/{customerId}")
	public ResponsePacket<Object> getAuthorizedtail(Authentication authentication,@RequestParam String customerId) {
		
		ResponsePacket<Object> getAadharDetails = new ResponsePacket<Object>();
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			getAadharDetails = aadharVerificationService.getAadharDetails(customerId);
			return getAadharDetails;

		} catch (Exception e) {
			getAadharDetails.setMessage(e.getMessage());
			logger.error( "getAuthorizedtail Error ::: "+e.getMessage(),e);
			getAadharDetails.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
			return getAadharDetails;

		}
	}
	
	@GetMapping("/setAadharEKYC")
	public ResponsePacket<Object> setAadharEKYC(Authentication authentication,@RequestParam String customerId) {
		
		ResponsePacket<Object> setAadharKYC = new ResponsePacket<>();
		try {
			
			setAadharKYC = aadharVerificationService.setAadharKYC(customerId);
			return setAadharKYC;

		} catch (Exception e) {
			setAadharKYC.setMessage(e.getMessage());
			logger.error( "Error :: {}  setAadharEKYC Error ::: {}",e.getMessage(),e);
			setAadharKYC.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
			return setAadharKYC;

		}
	}
	
	@PostMapping("/pandetails")
	public ResponsePacket<PanDetails> tartanPanverify(@RequestBody @Valid ValidatePanRequest request){
		try {
			logger.info("pandetails requstPacket : "+request);
			ResponsePacket<PanDetails> response = this.panService.tartanPanVerify(request);
			logger.info("pandetails response : "+response);
			return response;
		} catch (Exception e) {
			logger.error( "PanController Error ::: "+e.getMessage(),e);
			return new ResponsePacket<PanDetails>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_GET_DETAILS);
		}
	}
	
	// @PostMapping("/tartanAuthToken")
	// public String getTartanAuthToken(@RequestBody TartanAuthRequest request) {
	// 	String url = "https://api-ext-prod.tartanhq.com/aphrodite/api/auth/v1/authenticate";
	// 	HttpHeaders headers =new HttpHeaders();
	// 	headers.add("x-api-key", "VuEgWkFdVR3Gl7U8tLnBX2jQpY3gkpBR1j1znoSX");
	// 	HttpEntity<TartanAuthRequest> entity = new HttpEntity<TartanAuthRequest>(request, headers);
	// 	TartanAuthResponse response = restTemplate.exchange(url, HttpMethod.POST, entity, TartanAuthResponse.class).getBody();
	// 	return response.getToken();
	// }
}
