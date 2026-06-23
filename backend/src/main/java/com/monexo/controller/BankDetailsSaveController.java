package com.monexo.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.entity.BankDetailsSave;
import com.monexo.response.ResponsePacket;

@RestController
public class BankDetailsSaveController extends BaseController {
	
	private static final Logger logger = LogManager.getLogger(BankDetailsSaveController.class);
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/saveBankDetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)

	public ResponsePacket<Object> saveBankDetails(Authentication authentication,@RequestBody BankDetailsSave bankDetailsSave) throws Exception {
		Object authObj = commonService.getAuthCustomerId(authentication, bankDetailsSave.getCustomerId());
		if(authObj instanceof  ResponsePacket) {
			return (ResponsePacket<Object>)authObj;
		}
		bankDetailsSave.setCustomerId((String)authObj);	
		logger.info("saveBankDetails reqeust Packet :"+bankDetailsSave);
		ResponsePacket<Object> res = bankDetailsSaveService.saveBankDetails(bankDetailsSave);
		logger.info("saveBankDetails Resposne:"+res);
		return res;
		

	}
	
}
