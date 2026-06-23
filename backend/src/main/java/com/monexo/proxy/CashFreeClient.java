package com.monexo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.monexo.request.CashFreeAPIRequest;
import com.monexo.response.CashFreeAPIResponse;

@FeignClient(value = "cashfree-api", url = "${app.feign.config.cashfree-url}")
public interface CashFreeClient {

	@PostMapping(path = "/v2/cftoken/order", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	CashFreeAPIResponse getSFToken(@RequestHeader("x-client-id") String clientId,
			@RequestHeader("x-client-secret") String clientSecret, @RequestBody CashFreeAPIRequest request);

}
