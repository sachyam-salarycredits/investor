package com.monexo.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.MsipAmountTable;
import com.monexo.entity.MultipleSip;
import com.monexo.entity.SipTypeData;
import com.monexo.entity.sip.Sip;
import com.monexo.repository.MsipAmountRepo;
import com.monexo.repository.MultipleSipRepo;
import com.monexo.repository.SipRepository;
import com.monexo.repository.SipTypeRepo;
import com.monexo.response.ResponsePacket;
import com.monexo.service.MultipleSipService;
import com.monexo.service.SipService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
public class MultipleSIPController extends BaseController{
	
	@Autowired
	private SipTypeRepo sipTypeRepo;
	
	@Autowired
	private MultipleSipService multipleSipService;
	
	@Autowired
	private MsipAmountRepo msipAmountRepo;
	
	@Autowired
	private SipRepository sipRepository;
	
	@Autowired
	private MultipleSipRepo multipleSipRepo;
	
	private static final Logger logger = LogManager.getLogger(MultipleSIPController.class);
	
	@GetMapping("/multipleSipType")
	public ResponsePacket<Object> multipleSipType() {
		try {
			logger.info("multipleSipType request entered");
			List<SipTypeData> res = sipTypeRepo.findAll();
			return new ResponsePacket<Object>(res, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("Error at getting multipleSipType");
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
		
	}
	@GetMapping("/getListofSipData")
	public ResponsePacket<Object> mulipleSipData(Authentication authentication, @RequestParam String customerId){
		logger.info("getListofSipData API request :::: "+customerId);
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			ResponsePacket<Object> res = multipleSipService.multipleSipData(customerId);
			return res;
		}catch(Exception e) {
			logger.info("error at getListofSipData ::::"+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	@PostMapping("/uploadNachResponse")
	public ResponsePacket<String> uploadNachFile(@RequestBody MultipartFile nachExcel){
		ResponsePacket<String> res = new ResponsePacket<String>();
		logger.info("upload nach excel request entered :::");
		try {
			res = multipleSipService.uploadNachResponse(nachExcel);
			logger.info("uploadNachFile resposne :::"+res);
			return res;
		}catch(Exception e){
			logger.info("Error uploadNachFile API");
			return null;
		}
		
	}
	@GetMapping("/getMsipAmount")
	public ResponsePacket<Object> getMSipAmount(){
		List<MsipAmountTable> res = msipAmountRepo.findAll();
		logger.info("msip amount data:::"+res);
		return new ResponsePacket<Object>(res, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
	}
	
	@GetMapping("/updateOldSipdata")
	public ResponsePacket<Object> updateOldSip(){
		try {
			logger.info("request entered :::");
			List<MultipleSip> listOfSip = sipRepository.findAllSip();//data update 
			logger.info("data fetch count from sip table ::::"+listOfSip.size());
			multipleSipRepo.saveAll(listOfSip);
			return null;
		}catch(Exception e) {
			logger.info("updateOldSip :::"+e.getMessage(), e);
			return null;
		}
	}
}
