package com.monexo.serviceimpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;


import com.monexo.controller.SipController;
import com.monexo.security.rsa.RSAToken;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class OAuth2Client {
	
	private static final Logger logger = LogManager.getLogger(SipController.class);
	
	@Autowired
	private RestTemplate restTemplate;
	
	public JWTAccessTokenResp getAccessToken() {
    	
    	logger.info("generateToken request  : ");
		
		try {
	    	String PRIVATE_KEY = null;
	    	String file_path= getClass().getClassLoader().getResource("Private_key.pem").getPath();
	        String JWT_ALGORITHM = "RS256";
	        
	        String clientId = "0fefb49d-d066-40d7-897e-dbab05b24d18";
	        String clientSecret = "46Qq2sSaltJyWmasKwSnJiuR9j8y0QvDwVeRUAiX8hs_monexo1";
	        String authUrl = "https://app.uat-opt.idfcfirstbank.com/platform/oauth/oauth2/token";
	        String tokenUrl = "https://app.uat-opt.idfcfirstbank.com/platform/oauth/oauth2/token";
	       // String scope = "emandate-executeEmandate emandate-createEmandate emandate-merchantCheckTxnStatus emandate-validateVPA emandate-merchantPreDebitNotification";
	        String scope = "emandate-merchantCheckTxnStatus";
	        
	        UUID uuid = UUID.randomUUID();
			 String uid = (String) uuid.toString().replace("-", "").subSequence(0, 9);
			 System.out.println(uid);
			// Set the expiration time to 1 hour from now
			 	long nowMillis = System.currentTimeMillis();
		        Date issuedAt = new Date(nowMillis);
		        long expirationMillis = nowMillis + 3600000L;
		        Date expiration = new Date(expirationMillis);
	     // Create the JWT header
	        Map<String, Object> header = new HashMap<>();
	        header.put("alg", "RS256");
	        header.put("typ", "JWT");
	        header.put("kid", "46Qq2sSaltJyWmasKwSnJiuR9j8y0QvDwVeRUAiX8hs_monexo1");
	        
	        
	        // Create the JWT payload
	        Map<String, Object> payload = new HashMap<>();
	        payload.put("sub", clientId);
	        payload.put("iss", clientId);
	        payload.put("jti", "Monexo-"+ uid);
	        payload.put("aud", tokenUrl);
	        payload.put("exp", expiration.getTime() / 1000);
	        // Create the JWT
	        
	        String encode = Jwts.builder()
	                .setHeader(header)
	                .setClaims(payload)
	                .signWith( SignatureAlgorithm.forName(JWT_ALGORITHM),RSAToken.getPrivateKey(file_path))
	                .compact();
	        
	        System.out.println("*************");
	        System.out.println("encode");
	        System.out.println(encode);
	        System.out.println("*************");
	 
	      
	        
	        MultiValueMap<String,String>  mMap = new LinkedMultiValueMap<>();
	        mMap.add("grant_type","client_credentials");
	        mMap.add("scope", scope);
	        mMap.add("client_id", clientId);
	        mMap.add("client_assertion_type", "urn:ietf:params:oauth:client-assertion-type:jwt-bearer");
	        mMap.add("client_assertion", encode);
	        
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_FORM_URLENCODED,MediaType.APPLICATION_JSON));
			HttpEntity< MultiValueMap<String,String>> entity = new HttpEntity< MultiValueMap<String,String>>(mMap,headers);
	     
	        restTemplate.getMessageConverters().add(getMappingJackson2HttpMessageConverter());
	        JWTAccessTokenResp accessToken = restTemplate.exchange(tokenUrl, HttpMethod.POST, entity, JWTAccessTokenResp.class).getBody();
			System.out.println(accessToken);

			return accessToken;
	    }catch(Exception e) {
	    	    
	    	e.printStackTrace();
	    
	    }
		return null;
    	
    	
    }
	public MappingJackson2HttpMessageConverter getMappingJackson2HttpMessageConverter() {
	    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter = new MappingJackson2HttpMessageConverter();
	    mappingJackson2HttpMessageConverter.setSupportedMediaTypes(Collections.singletonList(MediaType.APPLICATION_FORM_URLENCODED));
	    return mappingJackson2HttpMessageConverter;
	}
    
}