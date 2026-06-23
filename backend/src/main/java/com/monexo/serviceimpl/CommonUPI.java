package com.monexo.serviceimpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.monexo.config.MonexoConstant;
import com.monexo.security.rsa.RSAToken;
import com.monexo.service.JwtTokenService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.commons.lang3.StringUtils;

@Service
public class CommonUPI  implements JwtTokenService{
	
	private static final Logger logger = LogManager.getLogger(CommonUPI.class);
	
	@Value("${authtwo.client_id}")
	private String clientId;
	
	@Value("${authtwo.kid}")
	private String kId;
	
	@Value("${authtwo.scope}")
	private String scope;
	
	@Value("${authtwo.token_url}")
	private String tokenURL;
	
	@Value("${authtwo.assertion_url}")
	private String assertionURL;
	
	@Value("${authtwo.auth_url}")
	private String authURL;

	@Autowired
	RestTemplate restTemplate;
	
	@Override
	public JWTAccessTokenResp getAccessToken() {
    	logger.info("generateToken request  : ");
		
    	String clientId = null;
        String JWT_ALGORITHM = null;
        String authUrl = null;
        String tokenUrl = null;
        String scope = null;
		try {
			//CHeck Once 
	    	String file_path= getClass().getClassLoader().
	    			getResource(MonexoConstant.PRIVATEKYFILENAME).getPath();
	        logger.info("private_key file path"+file_path);
	    		JWT_ALGORITHM = "RS256";
	    		clientId = this.clientId;
	    		authUrl = this.authURL;
	    		tokenUrl = this.tokenURL;
	    		scope = this.scope; 

	         UUID uuid = UUID.randomUUID();
			 String uid = (String) uuid.toString().replace("-", "").subSequence(0, 9);
			// Set the expiration time to 1 hour from now
			 	long nowMillis = System.currentTimeMillis();
		        Date issuedAt = new Date(nowMillis);
		        long expirationMillis = nowMillis + 3600000L;
		        Date expiration = new Date(expirationMillis);

		        // Create the JWT header
		        Map<String, Object> header = new HashMap<>();
		        header.put("alg", JWT_ALGORITHM);
		        header.put("typ", "JWT");
		        header.put("kid", kId);
	        
	        // Create the JWT payload
		        Map<String, Object> payload = new HashMap<>();
	        	payload.put("sub", clientId);
	        	payload.put("iss", clientId);
	        	payload.put("jti", "Monexo-"+ uid);
	        	payload.put("aud", tokenUrl);
	        	payload.put("exp", expiration.getTime() / 1000);
	        
	        
	        String encode = Jwts.builder()
	                .setHeader(header)
	                .setClaims(payload)
	                .signWith( SignatureAlgorithm.forName(JWT_ALGORITHM),RSAToken.getPrivateKey(file_path))
	                .compact();
	        logger.info("encode jwt {}", encode);
	 
	        MultiValueMap<String,String>  mMap = new LinkedMultiValueMap<>();
	        mMap.add("grant_type",MonexoConstant.CLIENT_CREDENTIALS);
	        mMap.add("scope", scope);
	        mMap.add("client_id", clientId);
	        mMap.add("client_assertion_type",MonexoConstant.CLIENT_ASSERTION_TYPE);
	        mMap.add("client_assertion", encode);
	        
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_FORM_URLENCODED,MediaType.APPLICATION_JSON));
			HttpEntity< MultiValueMap<String,String>> entity = new HttpEntity< MultiValueMap<String,String>>(mMap,headers);
	        restTemplate.getMessageConverters().add(getMappingJackson2HttpMessageConverter());
	        JWTAccessTokenResp accessToken = restTemplate.exchange(tokenUrl, HttpMethod.POST, entity, JWTAccessTokenResp.class).getBody();
	        logger.info("accessToken-->  {}", accessToken );
			return accessToken;
	    }catch(Exception e) {
	    	 logger.error("eror-->  {}",e);
	    }
		return null;
}
@Override
public MappingJackson2HttpMessageConverter getMappingJackson2HttpMessageConverter() {
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter = new MappingJackson2HttpMessageConverter();
    mappingJackson2HttpMessageConverter.setSupportedMediaTypes(Collections.singletonList(MediaType.APPLICATION_FORM_URLENCODED));
    return mappingJackson2HttpMessageConverter;
}

	public String getTimeStamp() {
		
		LocalDateTime currentDateTime = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
		String timestamp = currentDateTime.format(formatter);
		return  timestamp;
	}
	public String getUnqTxnNo(String cid) {
		String uniqueTxnId = null;
		UUID uuid = UUID.randomUUID();
		uniqueTxnId ="IDFMF"+cid.toString().replace("-","")+ uuid.toString().replace("-", "").subSequence(0, 18);
		return uniqueTxnId;
	}
	
	public HttpHeaders getMonexoHeader() {
		JWTAccessTokenResp accessToken = null ;
		accessToken = getAccessToken();				
		logger.info("generateToken response: " + accessToken.getAccess_token());
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken.getAccess_token());
		headers.add("correlationId", "1234567");
		headers.add("source", "MONEXO");
		return headers;
	}

	public Boolean getNameMatcher(String fromApi,String fromdbBankName) {		
	    double distance = StringUtils.getJaroWinklerDistance(fromApi, fromdbBankName);
	    logger.info("name match percantage::::{}", distance);
	    return distance>=0.75?true:false;
	}
}