package com.monexo.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.entity.pennydrop.PennyDropAPIResponse;
import com.monexo.request.PennyDropRequest;
import com.monexo.response.ResponsePacket;

@RestController
public class PennyDropController extends BaseController {
	private static final Logger logger = LogManager.getLogger(PennyDropController.class);

	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@PostMapping(path = "/validateAccount", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> validateAccount(Authentication authentication,@RequestBody  PennyDropRequest request) {
		Object authObj = null;
		//if ReferBy not null then use referBy CID for authentication otherwise use CID
		if(request.getReferBy() != null && !request.getReferBy().isEmpty()) {
			authObj = commonService.getAuthCustomerId(authentication, request.getReferBy());	
		}else {
			authObj = commonService.getAuthCustomerId(authentication, request.getCid());
		}
		
		if(authObj instanceof  ResponsePacket) {
			return (ResponsePacket)authObj;
		}
		logger.info("validateAccount CustomerId : {}", request);
		ResponsePacket<Object> response  = this.pennyDropServiceImpl.validateMemberAccount(request);
		logger.info("validateAccount Response : {}", response);
		return response;

	}

}
