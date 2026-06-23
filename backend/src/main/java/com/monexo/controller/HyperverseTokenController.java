package com.monexo.controller;

import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.request.HyperverseTokenRequest;
import com.monexo.response.HyperverseResponce;

@RestController
public class HyperverseTokenController extends BaseController {


	private static final Logger logger = LogManager.getLogger(HyperverseTokenController.class);


	@PostMapping(path = "/gethyperverse", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public HyperverseResponce getHyperverseToken(@RequestBody  HyperverseTokenRequest request) {
		try {
			logger.info("gethyperverse Reqeust Packet  "+request);
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			HttpEntity<HyperverseTokenRequest> entity = new HttpEntity<HyperverseTokenRequest>(request, headers);

			HyperverseResponce st = restTemplate.exchange("https://auth.hyperverge.co/login", HttpMethod.POST, entity, HyperverseResponce.class).getBody();
			logger.info("gethyperverse Response : "+st);
			return st;
		} catch (Exception e) {
			logger.error( "getHyperverseToken Error ::: "+e.getMessage(),e);
		}
		return null;
	}
}
