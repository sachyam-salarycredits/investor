package com.monexo.serviceimpl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.response.ResponsePacket;

@RestController
public class PinCodeGovtController {
	@Autowired
	private RestTemplate rest;
	private static final Logger logger = LogManager.getLogger(PinCodeGovtController.class);
	
	@GetMapping(value = {"/getGovtDataByPinCode/{pinCode}"})
	public ResponsePacket<Object> getPinCodeData(@PathVariable String pinCode) {
		try {
			logger.info("PinCode  :: "+pinCode);
			String resopnse = rest.getForEntity("https://api.data.gov.in/resource/0a076478-3fd3-4e2c-b2d2-581876f56d77?format=json&api-key=579b464db66ec23bdd000001be9925f848ef448249d6231c74b87637&filters[pincode]="+pinCode,
					String.class).getBody();
			Object object = new Gson().fromJson(resopnse, Object.class);
			logger.info("Response :: "+resopnse);
			return new ResponsePacket<Object>(object, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (RestClientException e) {
			logger.info("Api Error :::"+e.getLocalizedMessage()+"  eee ::: "+e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
}
