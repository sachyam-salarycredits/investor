package com.monexo.controller;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.client.utils.URIBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.monexo.config.MonexoConstant;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.MoActions;
import com.monexo.request.MoAttribute;
import com.monexo.request.MoEngageCreateRequest;
import com.monexo.request.MoEngageEventRequest;
import com.monexo.response.ResponsePacket;

@RestController
public class MoEngageController {
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	private UserDetailRepository userRepo;
	
	@Value("${moengage.app-id}")
	private String appId;
	
	@Value("${moengage.app-key}")
	private String appKey;
	
	@Value("${moengage.event-url}")
	private String moEventUrl;
	
	@Value("${moengage.create-url}")
	private String moCreateUrl;
	
	@Value("${moengage.mo-auth}")
	private String moAuth;
	//partner
	@Value("${moengage-partner.app-id}")
	private String partnerAppId;
	
	@Value("${moengage-partner.app-key}")
	private String partnerAppKey;
	
	@Value("${moengage-partner.event-url}")
	private String partnerMoEventUrl;
	
	@Value("${moengage-partner.create-url}")
	private String partnerMoCreateUrl;
	
	@Value("${moengage-partner.mo-auth}")
	private String partnerMoAuth;
	
	
	private static final Logger logger = LogManager.getLogger(MoEngageCreateRequest.class); 
	
	@PostMapping("/createMoeuser")
	public ResponsePacket<String> createUser(@RequestBody MoEngageCreateRequest request) {
		logger.info("create moUser request entered:::"+request);
		ResponsePacket<String> res= new ResponsePacket<String>();
		try {
			String url = null;
			String response = null;
			String partnerCID = userRepo.findPartnerById(request.getCustomer_id());
			logger.info("partner Customer id ::::"+partnerCID);
			if(partnerCID != null){
				res =createUserInvestor(request);
				res = createUserPartner(request);
			}else {
				res = createUserInvestor(request);
			} 
			return res;
		}catch(Exception e) {
			logger.info("MoEngage create user ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	public ResponsePacket<String> createUserInvestor(MoEngageCreateRequest request) {
		logger.info("create moUser request entered:::"+request);
		try {
			String url = null;
			String response = null;
			logger.info("INVESTOR moengage trigger");
			byte[] Authbyte = moAuth.getBytes();
			String basicAuth = Base64.getEncoder().encodeToString(Authbyte);
			logger.info("basic auth response "+basicAuth);
			HttpHeaders headers = new HttpHeaders();
			headers.setBasicAuth(basicAuth);
			HttpEntity<MoEngageCreateRequest> entity= new HttpEntity<MoEngageCreateRequest>(request, headers);

			url = UriComponentsBuilder.fromHttpUrl(moCreateUrl) 
			        .queryParam("app_id", appId)
			        .encode()
			        .toUriString();
			logger.info("create MOEuser url:::  "+url);
			
			response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody(); 
			logger.info("create MOEuser response:::  "+response);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("MoEngage create user ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	public ResponsePacket<String> createUserPartner(MoEngageCreateRequest request) {
		logger.info("create moUser request entered:::"+request);
		try {
			String url = null;
			String response = null;
			logger.info("PARTNER moengage trigger");
			byte[] Authbyte = partnerMoAuth.getBytes();
			String basicAuth = Base64.getEncoder().encodeToString(Authbyte);
			logger.info("basic auth response "+basicAuth);
			HttpHeaders headers = new HttpHeaders();
			headers.setBasicAuth(basicAuth);
			HttpEntity<MoEngageCreateRequest> entity= new HttpEntity<MoEngageCreateRequest>(request, headers);

			url = UriComponentsBuilder.fromHttpUrl(partnerMoCreateUrl) 
			        .queryParam("app_id", partnerAppId)
			        .encode()
			        .toUriString();
			logger.info("create MOEuser url:::  "+url);
			
			response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody();
			logger.info("create MOEuser response:::  "+response);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("MoEngage create user ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	@PostMapping("/moEventTrigger")
	public ResponsePacket<String> moEventTrigger(@RequestBody MoEngageEventRequest request) {
		logger.info("moEventTrigger request entered::::"+request);
		ResponsePacket<String> res= new ResponsePacket<String>();
		try {
			String url = null;
			String response = null;
			String partnerCID = userRepo.findPartnerById(request.getCustomer_id());
			logger.info("partner Customer id ::::"+partnerCID);
			if(partnerCID != null){
				res =moEventTriggerInvestor(request);
				res =moEventTriggerPartner(request);
			}else {
				res = moEventTriggerInvestor(request);
			}
			return res;
		}catch(Exception e) {
			logger.info("MoEngage create user ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	public ResponsePacket<String> moEventTriggerInvestor(MoEngageEventRequest request) {
		logger.info("moEventTrigger request entered::::"+request);
		try {
			String url = null;
			String response = null;
	/*generic API start */
			logger.info("INVESTOR moengage EVENT trigger");
			byte[] Authbyte = moAuth.getBytes();
			String basicAuth = Base64.getEncoder().encodeToString(Authbyte);
			HttpHeaders headers = new HttpHeaders();
			logger.info("basic auth response "+basicAuth);
			headers.setBasicAuth(basicAuth);
			HttpEntity<MoEngageEventRequest> entity= new HttpEntity<MoEngageEventRequest>(request, headers);
		
			url = UriComponentsBuilder.fromHttpUrl(moEventUrl) 
			        .queryParam("app_id", appId)
			        .encode()
			        .toUriString();
			logger.info("MOengage event trigger URL:::  "+url);
			response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody();
			logger.info("MOengage event trigger response:::  "+response);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
	/*generic API end */
		}catch(Exception e) {
			logger.info("MoEngage event trigger ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}

	public ResponsePacket<String> moEventTriggerPartner(MoEngageEventRequest request) {
		logger.info("moEventTrigger request entered::::"+request);
		try {
			String url = null;
			String response = null;
	/*generic API start */
			logger.info("PARTNER moengage EVENT trigger");
			byte[] Authbyte = partnerMoAuth.getBytes();
			String basicAuth = Base64.getEncoder().encodeToString(Authbyte);
			HttpHeaders headers = new HttpHeaders();
			logger.info("basic auth response "+basicAuth);
			headers.setBasicAuth(basicAuth);
			HttpEntity<MoEngageEventRequest> entity= new HttpEntity<MoEngageEventRequest>(request, headers);
		
			url = UriComponentsBuilder.fromHttpUrl(partnerMoEventUrl) 
			        .queryParam("app_id", partnerAppId)
			        .encode()
			        .toUriString();
			logger.info("MOengage event trigger URL:::  "+url);
			response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody();
			logger.info("MOengage event trigger response:::  "+response);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
	/*generic API end */
		}catch(Exception e) {
			logger.info("MoEngage create user ERROR:::::",e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	public void convertMOCreate(String type,String customerID,Map<String, Object> mapUser) {
		MoEngageCreateRequest request = new MoEngageCreateRequest();
		Object objUser = new Object();
		try {
			String strJson = new Gson().toJson(mapUser);
			objUser = new Gson().fromJson(strJson, Object.class);
			
			request.setType(type);
			request.setCustomer_id(customerID);
			request.setAttributes(objUser);
			logger.info("Converted moUser attribute request :::"+request);
			//trgger user attributes
			createUser(request);
		}catch(Exception e) {
			logger.error("Error for convert moEngage User attribute Trigger " + e.getMessage() + "  " + e);
		}
	}

	public void convertMOEvent(String type,String customerID,Map<String, Object> mapUser,String action) {
		MoEngageEventRequest request = new MoEngageEventRequest();
		List<MoActions> acreq= new ArrayList<MoActions>();
		MoActions ac = new MoActions();
		Object objUser = new Object();
		try {
			String strJson = new Gson().toJson(mapUser);
			objUser = new Gson().fromJson(strJson, Object.class);
			
			ac.setAttributes(objUser);
			ac.setAction(action);
			acreq.add(ac);
			
			request.setType(type);
			request.setCustomer_id(customerID);
			request.setActions(acreq);
			logger.info("Converted moEventTrigger request :::"+request);
			moEventTrigger(request);
		}catch(Exception e) {
			logger.error("Error for convert moEngage event Trigger " + e.getMessage() + "  " + e);
		}
	}

}
