package com.monexo.request;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class VerifyLoginOTPRequest {

	@NotEmpty(message = "mobile number should not be null or empty")
	@Size(min = 10, max = 10, message = "mobile number should be of 10 digits")
	private String mobileNumber;
	
	@NotEmpty(message = "otp should not be null or empty")
	private String otp;
	
	private String customerId;
	private boolean newMobileOtp;

	private String userType;
	
	private String ip;
	

}
