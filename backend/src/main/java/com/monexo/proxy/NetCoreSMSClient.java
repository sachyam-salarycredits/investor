package com.monexo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "netcore-sms-otp", url = "${app.feign.config.netcore-url}")
public interface NetCoreSMSClient {
	
	@GetMapping(path = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	void sendOtp(@RequestParam(name = "feedid", required = true) String feedid,
			@RequestParam(name = "To", required = true) String mobileNum,
			@RequestParam(name = "Text", required = true) String text,
			@RequestParam(name = "username", required = true) String username,
			@RequestParam(name = "password", required = true) String password,
			@RequestParam(name = "senderid", required = true) String senderid);

}
