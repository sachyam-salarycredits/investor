package com.monexo.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.response.ResponsePacket;
import com.monexo.service.UpdateUserAddressService;

@RestController
public class AddressController extends BaseController {

	private static final Logger logger = LogManager.getLogger(UpdateUserAddressService.class);

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/updateOfficeAddress", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> upDateOfficeAddre(Authentication authentication,
			@RequestBody OfficeAddress officeAddress) throws Exception {
		Object authObj = commonService.getAuthCustomerId(authentication, officeAddress.getCustomerId());
		if (authObj instanceof ResponsePacket) {
			return (ResponsePacket<Object>) authObj;
		}

		officeAddress.setCustomerId((String) authObj);
		logger.info("updateOfficeAddress :: Reqeust Packet =" + officeAddress);
		ResponsePacket<Object> response = addressService.updateofficeAddress(officeAddress);
		logger.info("updateOfficeAddress :: Response =" + response);
		return response;

	}

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/updateResidentAddress", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> upDateResidentAddre(Authentication authentication,
			@RequestBody ResidenceAddress residenceAddress) throws Exception {
		Object authObj = commonService.getAuthCustomerId(authentication, residenceAddress.getCustomerId());
		if (authObj instanceof ResponsePacket) {
			return (ResponsePacket<Object>) authObj;
		}
		residenceAddress.setCustomerId((String) authObj);
		logger.info("residenceAddress :: Reqeust Packet =" + residenceAddress);
		ResponsePacket<Object> response = addressService.updateResidentAddress(residenceAddress);
		logger.info("residenceAddress :: Response =" + response);
		return response;
	}

}
