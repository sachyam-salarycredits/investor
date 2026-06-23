package com.monexo.service;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.monexo.proxy.SFTokenClient;
import com.monexo.request.SegmentRequest;
import com.monexo.response.SalesForceTokenResponse;
import com.monexo.serviceimpl.CommonService;
import com.utility.HeaderComponent;

@Service
public class SegmentTriggerService {
	
//	@Value("${salesforce.token.username}")
//	private String userName;
//
//	@Value("${salesforce.token.password}")
//	private String password;
//
//	@Value("${salesforce.token.grant_type}")
//	private String grant_type;
//
//	@Value("${salesforce.token.client_id}")
//	private String client_id;
//
//	@Value("${salesforce.token.client_secret}")
//	private String client_secret;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	HeaderComponent headerComponent;
	
//	@Autowired
//	private SFTokenClient sfTokenClient;
	
	@Value("${salesforce.apiurl.addusersegmentUrl}")
	private String addusersegmentUrl;
	
	@Value("${salesforce.apiurl.removeusersegmentUrl}")
	private String removeusersegmentUrl;
	
	@Autowired
	CommonService commonService;
	
	private static final Logger logger = LogManager.getLogger(SegmentTriggerService.class);
	
	
	public String getSalesForceToken() {
//		SalesForceTokenResponse sfToken = this.sfTokenClient.getSFToken(userName, password, grant_type, client_id,
//				client_secret);
		return commonService.getSalesfToken();
	}
	public void segmentTrigger(SegmentRequest SegmentRequest, String cid) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.add("partner-key", "DlKkmPzxi9fRTADcDNHwKlYrF6p4rvaBzEDGYedK");
			headers.setContentType(MediaType.APPLICATION_JSON);
	
			String apiName = addusersegmentUrl+"/"+cid+"/add_segment";
			logger.info("add Segment API=== "+apiName);
			
			HttpEntity<SegmentRequest> entity = new HttpEntity<SegmentRequest>(SegmentRequest, headers);
			
			String str = restTemplate.exchange(apiName, HttpMethod.POST, entity, String.class).getBody();
		
			logger.info("SegmentTriggerResponse=== "+str);
		
		}
		
		catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
		}

	}
	
	
	public void removeSegmentTrigger(SegmentRequest SegmentRequest, String cid) {
		
		logger.info("Remove Segment trigger Request Packet :: " + SegmentRequest);
		
		try {
			
			HttpHeaders headers = new HttpHeaders();
			headers.add("partner-key", "DlKkmPzxi9fRTADcDNHwKlYrF6p4rvaBzEDGYedK");
			headers.setContentType(MediaType.APPLICATION_JSON);
	
			String apiName = removeusersegmentUrl+"/"+cid+"/remove_segment";
			logger.info("remove Segment API=== "+apiName);
			
			HttpEntity<SegmentRequest> entity = new HttpEntity<SegmentRequest>(SegmentRequest, headers);
			
			String str = restTemplate.exchange(apiName, HttpMethod.POST, entity, String.class).getBody();
		
			logger.info("RemoveSegmentTriggerResponse=== "+str);
		
		}
		
		catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
		}

	}

}
