package com.monexo.controller;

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
import com.monexo.entity.AutoInvestment;
import com.monexo.request.CommonRequest;
import com.monexo.response.ResponsePacket;

@RestController
public class AutoinvestmentController extends BaseController {
	private static final Logger logger = LogManager.getLogger(AutoinvestmentController.class);

	@SuppressWarnings("unchecked")
	@PostMapping("/saveandModifyAutoInvestments")
	public ResponsePacket<Object> autoInvestmentDetailsSave(Authentication authentication,@RequestBody AutoInvestment autoInvestment) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, autoInvestment.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			autoInvestment.setCustomerId((String)authObj);
			logger.info("saveandModifyAutoInvestments request Packet : "+autoInvestment);
			ResponsePacket<Object> res = autoinvestmentService.saveDetails(autoInvestment);
			logger.info("saveandModifyAutoInvestments Response: "+res);
            return res;
		} catch (Exception e) {
			logger.error("AutoinvestmentController Error ::: " + e.getMessage(), e);
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);

	}

	@SuppressWarnings("unchecked")
	@PostMapping("/autoTongle")
	public ResponsePacket<Object> autoTongle(Authentication authentication,@RequestBody CommonRequest commonRequest) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, commonRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			commonRequest.setCustomerId((String)authObj);
			logger.info("autoTongle request Packet : "+commonRequest);
			ResponsePacket<Object> res = autoinvestmentService.tongleAutoUpdate(commonRequest);
			logger.info("autoTongle response: "+commonRequest);
			return res;

		} catch (Exception e) {
			logger.error(" Error ::: " + e.getMessage(), e);
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);

	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getAutoinvestmentDetails")
	public ResponsePacket<Object> getautoinvestDetails(Authentication authentication,@RequestParam("customerId") String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			if (StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			logger.info("getAutoinvestmentDetails customerId: "+customerId);
			ResponsePacket<Object> res =  autoinvestmentService.getAutoInvestmentdetails(customerId);
			logger.info("getAutoinvestmentDetails response: "+res);
			return res;
		} catch (Exception e) {
			logger.error("AutoinvestmentController Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}

	}
	
	@GetMapping("/getAutoinvestDate")
	public ResponsePacket<Object> getAutoinvestDate(){
		try {
			logger.info("getAutoinvestDate started");
			return autoinvestmentService.getAutoinvestDate();
		} catch (Exception e) {
			logger.error("Error :: {} getAutoinvestDate Error ::: {} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

}