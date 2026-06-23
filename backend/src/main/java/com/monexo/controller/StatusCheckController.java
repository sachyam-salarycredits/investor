package com.monexo.controller;

import java.util.Base64;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.amazonaws.util.StringUtils;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.StatusTable;
import com.monexo.request.VideoStatus;
import com.monexo.response.ResponsePacket;

@RestController
public class StatusCheckController extends BaseController {


	
	private static final Logger logger = LogManager.getLogger(StatusCheckController.class);

	@SuppressWarnings("unchecked")
	@GetMapping("/checkstatus")
	public ResponsePacket<Object> checkStatus(Authentication authentication,@RequestParam("customerId") String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			if(StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.CUSTOMER_ID_CANNOT_BE_NULL_OR_EMPTY);
			}
			logger.info("checkstatus CustomerId : "+customerId);
			ResponsePacket<Object> respponse = statusCheckService.statusCheck(customerId);
			logger.info("checkstatus Response : "+respponse);
			return respponse;
		} catch (Exception e) {
			logger.error( "checkStatus Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
	}
	@SuppressWarnings("unchecked")
	@GetMapping("/v2/checkstatus")
	public ResponsePacket<Object> checkStatusv2(Authentication authentication,@RequestParam("customerId") String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			if(StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.CUSTOMER_ID_CANNOT_BE_NULL_OR_EMPTY);
			}
			logger.info("checkstatus v2 CustomerId : "+customerId);
			ResponsePacket<Object> respponse = statusCheckService.statusCheckV2(customerId);
			logger.info("checkstatus Response : "+respponse);
			respponse.setData(commonService.getBase64UIDemandForEnc(respponse.getData()));
			return respponse;
		} catch (Exception e) {
			logger.error( "checkStatus Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
	}
	
	@PostMapping("/videoStatus")
	public ResponsePacket<Object> videoStatus(Authentication authentication,@RequestBody VideoStatus videostatus){
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, videostatus.getCustomerId());
			if (authObj instanceof ResponsePacket) {
				return (ResponsePacket<Object>) authObj;
			}
			logger.info("checkstatus CustomerId :::::{}",videostatus);
			StatusTable statusTable = statusTableRepository.findByCustomerId(videostatus.getCustomerId());
			statusTable.setYoutube_video(videostatus.getIsViewed());
			statusTableRepository.save(statusTable);
			
			ResponsePacket<Object> response = statusCheckService.statusCheck(videostatus.getCustomerId());
			logger.info("checkstatus Response : "+response);
			response.setData(commonService.getBase64UIDemandForEnc(response.getData()));
			return response;
		}catch(Exception e) {
			logger.info("video status error  :::::", e.getMessage());
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
		
	}

}
