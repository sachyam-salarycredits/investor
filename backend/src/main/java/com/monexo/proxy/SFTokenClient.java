package com.monexo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.monexo.response.SalesForceTokenResponse;

@FeignClient(value = "sf-token", url = "${app.feign.config.sf-token-url}")
public interface SFTokenClient {

	@PostMapping(path = "", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	SalesForceTokenResponse getSFToken(@PathVariable("username") String userName,
			@PathVariable("password") String password, @PathVariable("grant_type") String grant_type,
			@PathVariable("client_id") String client_id, @PathVariable("client_secret") String client_secret);

	
	
}
