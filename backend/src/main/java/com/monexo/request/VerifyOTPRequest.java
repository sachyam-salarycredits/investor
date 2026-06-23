package com.monexo.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOTPRequest {

	private String mobileNumber;
	private String otp;
	private String userType;
	
}