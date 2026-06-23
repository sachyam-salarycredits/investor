package com.monexo.response;

public class UserDetailsResponse {

	private String customerId;
	private String email;
	private String phoneNumber;
	private String fullName;
	private String profileUrl;
	private String aadharNumber;

	public UserDetailsResponse(String customerId, String email, String phoneNumber, String fullName,
			String profileUrl,String aadharNumber) {
		super();
		this.customerId = customerId;
		this.email = email;
		this.phoneNumber = phoneNumber;
		this.fullName = fullName;
		this.profileUrl = profileUrl;
		this.aadharNumber = aadharNumber;
	}

	
	public String getAadharNumber() {
		return aadharNumber;
	}


	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}


	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getProfileUrl() {
		return profileUrl;
	}

	public void setProfileUrl(String profileUrl) {
		this.profileUrl = profileUrl;
	}


	@Override
	public String toString() {
		return "UserDetailsResponse [customerId=" + customerId + ", email=" + email + ", phoneNumber=" + phoneNumber
				+ ", fullName=" + fullName + ", profileUrl=" + profileUrl + ", aadharNumber=" + aadharNumber + "]";
	}

	
}
