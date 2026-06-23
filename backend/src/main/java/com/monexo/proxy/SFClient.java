package com.monexo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.monexo.request.SFCustomerIdAPIRequest;

@FeignClient(value = "sf-customerId", url = "${app.feign.config.sf-cid-url}")
public interface SFClient {
	
	@PostMapping(path = "/services/apexrest/REST_Pan/", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	feign.Response getSFCustomerId(@RequestHeader("Authorization") String authToken, @RequestBody SFCustomerIdAPIRequest request);

}
