package com.monexo.request;

public class OTPRequest {
	private String mobileNumber;

	public String getMobileNumber() {
		return this.mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	@Override
	public String toString() {
		return "OTPRequest [mobileNumber=" + mobileNumber + "]";
	}

}
