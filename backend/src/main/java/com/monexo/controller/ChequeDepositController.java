package com.monexo.controller;

import java.io.IOException;
import java.text.ParseException;

import javax.validation.constraints.NotBlank;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.util.StringUtils;
import com.monexo.config.MonexoConstant;
import com.monexo.response.ResponsePacket;

@RestController
public class ChequeDepositController  extends BaseController{
	private static final Logger logger = LogManager.getLogger(ChequeDepositController.class);


	@SuppressWarnings("unchecked")
	@PostMapping("/saveChequeDepositoryUpload")
	public ResponsePacket<Object> uploadFile(Authentication authentication,@RequestParam("file") @NotBlank MultipartFile file,
			@RequestParam("customerId") @NotBlank String customerId,
			@RequestParam("chequeNnumber") String chequeNnumber,@RequestParam("ip") String ip,
			@RequestParam("enterAmount") @NotBlank int enterAmount) throws Exception {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			logger.info("saveChequeDepositoryUpload Reqeust Packet  CID="+customerId+",amount="+enterAmount);
			ResponsePacket<Object> response =  chequeDepositService.store(file, customerId,chequeNnumber,ip, enterAmount);
			logger.info("saveChequeDepositoryUpload response :"+response);
			return response;
		} catch (Exception e) {
			logger.error( "ChequeDepositController Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_SAVE);
		}
	}

	
	@SuppressWarnings("unchecked")
	@GetMapping("/getChequeDetails")
	public ResponsePacket<Object> getfiledetail(Authentication authentication,@RequestParam("customerId") String customerId) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			logger.info("getChequeDetails cid :"+customerId);
			if (StringUtils.isNullOrEmpty(customerId)) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_CUSTOMERID);
			}
			ResponsePacket<Object> res= chequeDepositService.getChequedetails(customerId);
			logger.info("getChequeDetails response :"+res);
			return res;
		} catch (Exception e) {
			logger.error( "getChequeDetails Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"),MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
		} 

	}


	@SuppressWarnings("unchecked")
	@PostMapping("/saveAuthorizedSignatory")
	public ResponsePacket<Object> saveAuthorizedsignatory(Authentication authentication,@RequestParam("file") MultipartFile file,
			@RequestParam("customerId") String customerId,
			@RequestParam("authorizedSignatoryName") String authorizedSignatoryName, @RequestParam("date") String date,
			@RequestParam("aadharNumber") String aadharNumber) throws IOException, ParseException {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			logger.info("saveAuthorizedSignatory reqeust Packet : customerId ="+customerId+", Aadhar Numner = "+aadharNumber+", Date = "+date);
			ResponsePacket<Object> res = authorizedSignatoryservice.stores(file, customerId, authorizedSignatoryName, aadharNumber, date);
		    logger.info("saveAuthorizedSignatory Response : "+res);
			return res;
		} catch (Exception e) {
			logger.error( "saveAuthorizedSignatory Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_SAVE);
		}
	}


	@SuppressWarnings("unchecked")
	@GetMapping("/getAuthorizedSignatory")
	public ResponsePacket<Object> getAuthorizedtail(Authentication authentication,@RequestParam String customerId)throws Exception {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			logger.info("saveAuthorizedSignatory getAuthorizedSignatory : customerId ="+customerId);
			ResponsePacket<Object> res =  authorizedSignatoryservice.getauthorizedDetails(customerId);
			logger.info("saveAuthorizedSignatory response="+res);
			return res;
		} catch (Exception e) {
			logger.error( "getAuthorizedSignatory Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_GET_DETAILS);
		}
	}
}
