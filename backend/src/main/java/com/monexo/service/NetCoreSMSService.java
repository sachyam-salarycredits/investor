package com.monexo.service;

import com.monexo.exception.InvalidRequestException;
import com.monexo.request.OTPRequest;
import com.monexo.response.ResponsePacket;

public interface NetCoreSMSService {
	ResponsePacket<Object> sendOtp(OTPRequest request) throws InvalidRequestException;
}
