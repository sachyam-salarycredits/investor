package com.monexo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.monexo.request.KarzaRequest;
import com.monexo.response.KarzaResponse;



@FeignClient(value = "karza-pan-validate", url = "${app.feign.config.pan-url}")
public interface KarzaClient {

	@PostMapping(path = "/v3/pan-profile", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	KarzaResponse validatePan(@RequestHeader("x-karza-key") String key, @RequestBody KarzaRequest request);

}
