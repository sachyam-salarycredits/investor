package com.monexo.controller;

import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.request.PennyDropRequest;
import com.monexo.response.CashfreeAuthorizeDTO;
import com.monexo.response.CashfreeAuthorizeResponse;
import com.monexo.response.CashfreeBankverifyResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.service.CashfreeBankVerificationService;



@RestController
public class CashfreeBankVerificationController extends BaseController {
	private static final Logger logger = LogManager.getLogger(CashfreeBankVerificationController.class);

	@Autowired
	CashfreeBankVerificationService cashfreeBankVerificationService;
	
	@Value("${cashfree.verify.clientId}")
	protected String clientId;
	
	@Value("${cashfree.verify.clientsecret}")
	protected String clientSecret;
	
	@Value("${cashfree.authorize}")
	protected String authorize_api;
	
	@PostMapping("/verifyBankAC")
	public ResponsePacket<Object> verifyBankAC(Authentication authentication,@RequestBody PennyDropRequest request){
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCid());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			logger.info("cashfree bankverification request::::::"+request);
			ResponsePacket<Object> response = new ResponsePacket<Object>();
			response = cashfreeBankVerificationService.verifyBankAC(request);
			logger.info("cashfree bankverify response:::::::"+response);
			return response;
		} catch (Exception e) {
			logger.error("Cashfree bank verification Error ::: " + e.getMessage(), e);
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		
	}
	
	@PostMapping("/authorize")
	public String getCashfreeAuthToken() {
		String bearer_token = null;
		try{
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.add("x-client-id", clientId);
			headers.add("x-client-secret", clientSecret);
			
			HttpEntity<String> entity = new HttpEntity<String>(headers);
			String response_str = restTemplate.exchange(authorize_api, HttpMethod.POST, entity, String.class).getBody();
			System.out.println("authorize api response String:::::::"+response_str);
//			CashfreeBankverifyResponse<CashfreeAuthorizeDTO> cashfreeAuthorizeDTO = new CashfreeBankverifyResponse<CashfreeAuthorizeDTO>();
			CashfreeAuthorizeResponse response = new Gson().fromJson(response_str,  CashfreeAuthorizeResponse.class);
			System.out.println("authorize api response class:::::::"+response);
			if(response != null && response.getSubCode() == 200)
				bearer_token = response.getData().getToken();
//			System.out.println("bearer token::::::"+bearer_token);
		}catch(Exception e){
			logger.info("cashfree auth token error::::"+e, e.getMessage());
		}
		return bearer_token;
	}
}
