package com.monexo.controller;

import javax.validation.Valid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.amazonaws.util.StringUtils;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.NomineeDetails;
import com.monexo.response.ResponsePacket;

@RestController
public class NomineeDetailsController extends BaseController{

	private static final Logger logger = LogManager.getLogger(NomineeDetailsController.class);

	@SuppressWarnings("unchecked")
	@PostMapping("/savenomineeDetails")
	public ResponsePacket<Object> saveNomineeDetails(Authentication authentication,@RequestBody @Valid NomineeDetails details) {
		Object authObj = commonService.getAuthCustomerId(authentication, details.getCustomerId());
		if(authObj instanceof  ResponsePacket) {
			return (ResponsePacket<Object>)authObj;
		}
		details.setCustomerId((String)authObj);
		logger.info("savenomineeDetails request Packet : "+details);
		ResponsePacket<Object> response = detailsService.saveNomineeDetails(details);
		logger.info("savenomineeDetails response : "+response);
		return response;
		
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getnomineeDetails")
	public ResponsePacket<Object> getNomineeDetails(Authentication authentication,@RequestParam String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			logger.info("getnomineeDetails CustomerId : "+customerId);
			if(StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			ResponsePacket<Object> response = detailsService.getNomineeDetails(customerId);
			logger.info("getnomineeDetails response : "+response);
			return response;
		} catch (Exception e) {
			logger.error( "getNomineeDetails Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_GET_DETAILS);
		}
	}
}