package com.monexo.request;

import javax.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;

/*When newMobileOtp true then coming request related to update profile 
mean here phoneNo filed (new mobile number ), oldPhoneNo(Current user phone (JWT user))*/
@Getter
@Setter
public class LoginRequest {
	
	@NotEmpty(message = "phone no should not be null or empty")
	private String phoneNo;

	private String oldPhoneNo;
	
	private boolean newMobileOtp;

	private String userType;
	
	@Override
	public String toString() {
		return "LoginRequest [phoneNo=" + phoneNo + ", oldPhoneNo=" + oldPhoneNo + ", newMobileOtp=" + newMobileOtp
				+ "]";
	}
}
