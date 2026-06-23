package com.monexo.controller;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesforceMarketResponsePacket;
import com.monexo.response.StatementResponse;

@RestController
public class StatementController extends BaseController{

	private static final Logger logger = LogManager.getLogger(StatementController.class);

	@GetMapping(path = "/getStatement")
	public SalesforceMarketResponsePacket getStatement(Authentication authentication,@RequestParam String customerId) {
		SalesforceMarketResponsePacket response = new SalesforceMarketResponsePacket();
		try {

			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return new SalesforceMarketResponsePacket<Object>(null,"401","Unauthorized");
			}
			customerId = (String)authObj;
			String apiName = statementUrl + "/?customerId=" + customerId;
			logger.info("getStatement API=== {}",apiName);
			HttpEntity<StatementResponse> entity = new HttpEntity<StatementResponse>(
					headerComponent.getHttpHeader(getSalesForceToken()));

			response = restTemplate.exchange(apiName, HttpMethod.GET,
					entity, SalesforceMarketResponsePacket.class).getBody();
			logger.info("getStatement response=== {}",response);
			return response;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :: {} StatementController getStatement Error :::{} " , e.getMessage(), e);

			return  new SalesforceMarketResponsePacket(null, "400",null);
		}
	}
	@GetMapping(path = "/getPartnerStatement")
	public SalesforceMarketResponsePacket getPartnerStatement(Authentication authentication,@RequestParam String customerId) {
		SalesforceMarketResponsePacket response = new SalesforceMarketResponsePacket();
		try {
			
			// Validate JWT token
//			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
//			if(authObj instanceof  ResponsePacket) {
//				return new SalesforceMarketResponsePacket<Object>(null,"401","Unauthorized");
//			}
//			customerId = (String)authObj;
			//prepare partner statement URL
			String apiName = partnerStatementUrl + "/?customerId=" + customerId;
			logger.info("getPartnerStatement API=== {}",apiName);
			HttpEntity<StatementResponse> entity = new HttpEntity<StatementResponse>(
					headerComponent.getHttpHeader(getSalesForceToken()));

			//salesforce API call and get response
			response = restTemplate.exchange(apiName, HttpMethod.GET,
					entity, SalesforceMarketResponsePacket.class).getBody();
			logger.info("getPartnerStatement response=== {}",response);
			return response;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :: {} StatementController getPartnerStatement Error :::{} " , e.getMessage(), e);

			return  new SalesforceMarketResponsePacket(null, "400",null);
		}
	}


}