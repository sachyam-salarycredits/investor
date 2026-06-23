//package com.monexo.proxy;
//
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestHeader;
//
//import com.monexo.request.CashFreeAPIRequest;
//import com.monexo.response.CashFreeAPIResponse;
//
//@FeignClient(value = "nominee-client", url = "${app.feign.config.sf-nominee-url}")
//public interface NomineeClient {
//	
//	@PutMapping(path = "/v2/cftoken/nomiee", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	CashFreeAPIResponse getSFToken(@RequestHeader("x-client-id") String clientId,
//			@RequestHeader("x-client-secret") String clientSecret, @RequestBody CashFreeAPIRequest request);
//
//}
