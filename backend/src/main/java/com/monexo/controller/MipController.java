package com.monexo.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.MipOption;
import com.monexo.entity.MipPartner;
import com.monexo.request.CommonRequest;
import com.monexo.request.MipRequest;
import com.monexo.response.ResponsePacket;

@RestController
public class MipController extends BaseController {


	private static final Logger logger = LogManager.getLogger(MipController.class);


	@GetMapping("/getMipDetails")
	public ResponseEntity<?> getMipDetails() {
		try {
			List<MipOption> list = mipService.getMipDetails();
			return new ResponseEntity<>(new ResponsePacket<Object>(list,MonexoConstant.statusCode.get("200"), MonexoConstant.MIP_DETAILS), HttpStatus.OK);
		} catch (Exception e) {
			System.out.println("Error ::: MipController -->getMipDetails() " + e);
			logger.error( "getMipDetails Error ::: "+e.getMessage(),e);
			return new ResponseEntity<>(null, HttpStatus.OK);
		}
	}

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/saveMipDetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> saveMipDetails(Authentication authentication,@RequestBody MipRequest mipRequest) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, mipRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>((ResponsePacket<Object>)authObj, HttpStatus.OK);
			}
			mipRequest.setCustomerId((String)authObj);
			logger.info("saveMipDetails request Packet : "+mipRequest);
			Object response = mipService.saveMipDetails(mipRequest);
			logger.info("saveMipDetails response : "+response);			
			return new ResponseEntity<>(response, HttpStatus.OK);
		} catch (Exception e) {
			System.out.println("Error ::: MipController -->getMipDetails() " + e);
			logger.error( "saveMipDetails Error ::: "+e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("400"), e.getMessage()), HttpStatus.OK);
		}
	}
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/mipTongle", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> mipTongle(Authentication authentication,@RequestBody CommonRequest mipCommonRequest) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, mipCommonRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>((ResponsePacket<Object>)authObj, HttpStatus.OK);
			}
			mipCommonRequest.setCustomerId((String)authObj);
			logger.info("mipTongle request Packet : "+mipCommonRequest);
			Object response = mipService.mipTongleUpdate(mipCommonRequest);
			logger.info("mipTongle response: "+response);
			return new ResponseEntity<>(response, HttpStatus.OK);
		} catch (Exception e) {
			logger.error( " Error ::: "+e.getMessage()+"  "+e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("400"), e.getMessage()), HttpStatus.OK);
		}
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getMipDetail")
	public ResponsePacket<Object> getMipDetail(Authentication authentication,@RequestParam("customerId") String customerId) throws Exception {
		
		Object authObj = commonService.getAuthCustomerId(authentication, customerId);
		if(authObj instanceof  ResponsePacket) {
			return (ResponsePacket<Object>)authObj;
		}
		customerId=(String)authObj;
		logger.info("getMipDetail CustomerID : "+customerId);
		ResponsePacket<Object> response = mipService.getMipDetail(customerId);
		logger.info("getMipDetail response : "+response);
		return response;
	}
	
	
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/savePartnerAndCause", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> savePartnerList(Authentication authentication,@RequestHeader("username") String username,@RequestBody List<MipPartner> request) {

		try {
			Object authObj = commonService.getAuthMobile(authentication, username);
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>((ResponsePacket<Object>)authObj, HttpStatus.OK);
			}
			logger.info("savePartnerAndCause request Packet : "+request);
			Object response = mipService.savePartnerList(request);
			logger.info("savePartnerAndCause response : "+response);			
			return new ResponseEntity<>(response, HttpStatus.OK);
		} catch (Exception e) {
			logger.error( "savePartnerAndCause Error ::: "+e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), e.getMessage()), HttpStatus.OK);
		}
	}
}