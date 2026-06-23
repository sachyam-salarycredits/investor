package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Id;


public class OtpVerification {
     
	
	@Id
	@Column(name = "mobilenumber")
	private String mobileNumber;
	
	@Column(name = "mobileotp")
	private String mobileOtp;

	public String getMobileNumber() {
		return this.mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getMobileOtp() {
		return this.mobileOtp;
	}

	public void setMobileOtp(String mobileOtp) {
		this.mobileOtp = mobileOtp;
	}
	
	
	

}

