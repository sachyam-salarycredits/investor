package com.monexo.request;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CustomerIdRequest {

	@NotEmpty(message = "otp should not be null or empty")
	private String otp;

	@NotEmpty(message = "pan should not be null or empty")
	private String pan;

	@NotEmpty(message = "email should not be null or empty")
	@Email
	private String email;
	
	private String ip;
	
	private String aadharNumber;

	@NotEmpty(message = "phone should not be null or empty")
	@Size(min = 10, max = 10, message = "phone no should be of 10 digits")
	private String phone;
	
	private String userType;
	
	private String referBy;
	
	private String customerId;
	
	@Override
	public String toString() {
		return "CustomerIdRequest [otp=" + otp + ", pan=" + pan + ", email=" + email + ", ip=" + ip + ", aadharNumber="
				+ aadharNumber + ", phone=" + phone + "]";
	}
	
	

}
