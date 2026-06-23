package com.monexo.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.request.FlyyUserTokenRequest;
import com.monexo.response.ResponsePacket;


@RestController
public class FlyyTriggerController extends BaseController{

	private static final Logger logger = LogManager.getLogger(FlyyTriggerController.class);
	
	@PostMapping("/FlyyUserToken")
	public ResponsePacket<Object> flyyUserToken(@RequestBody FlyyUserTokenRequest flyyUserTokenRequest){
		
		logger.info("FlyyUserToken controller started request:: {}",flyyUserTokenRequest);
		//Get userToken from flyyUserToken API
		ResponsePacket<Object> response = flyyTriggerService.flyyUserToken(flyyUserTokenRequest);
		logger.info("FlyyUserToken Response:: {}",response);
		return response;
	}
}
