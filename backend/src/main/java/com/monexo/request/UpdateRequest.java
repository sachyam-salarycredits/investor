package com.monexo.request;

public class UpdateRequest {

	private String customerId;
	private String phoneNumber;
	private String email;
	private String aadharNumber;
	

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	@Override
	public String toString() {
		return "UpdateRequest [customerId=" + customerId + ", phoneNumber=" + phoneNumber + ", email=" + email
				+ ", aadharNumber=" + aadharNumber + "]";
	}

	

}
