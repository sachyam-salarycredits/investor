//package com.monexo.proxy;
//
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestHeader;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import com.monexo.request.PennyDropAPIRequest;
//import com.monexo.response.PennyDropAPIResponse;
//
//@FeignClient(value = "pennydrop", url = "${app.feign.config.penny-drop-url}")
//public interface PennyDropClient {
//	
//	@PostMapping(path = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	PennyDropAPIResponse validateAccount(@RequestParam(value="apikey") String apikey, @RequestHeader("Sign") String sign,@RequestHeader("TimeStamp") String timestamp, @RequestBody PennyDropAPIRequest request);
//
//}
