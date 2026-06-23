package com.monexo.response;

public class AadharVerificationDetailsResponse {

	private String fullName;
	private String dateOfBirth;
	private String gender;
	private String aadharCardNumber;
	private String address;
	private boolean facematch;
	private String facematchScore;
	private String profileImageUrl;
	private String aadharfrontImageUrl;
	private String aadharbackImageUrl;

	public AadharVerificationDetailsResponse(String fullName, String dateOfBirth, String gender,
			String aadharCardNumber, String address, boolean facematch, String facematchScore, String profileImageUrl,
			String aadharfrontImageUrl, String aadharbackImageUrl) {
		super();
		this.fullName = fullName;
		this.dateOfBirth = dateOfBirth;
		this.gender = gender;
		this.aadharCardNumber = aadharCardNumber;
		this.address = address;
		this.facematch = facematch;
		this.facematchScore = facematchScore;
		this.profileImageUrl = profileImageUrl;
		this.aadharfrontImageUrl = aadharfrontImageUrl;
		this.aadharbackImageUrl = aadharbackImageUrl;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getAadharCardNumber() {
		return aadharCardNumber;
	}

	public void setAadharCardNumber(String aadharCardNumber) {
		this.aadharCardNumber = aadharCardNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public boolean isFacematch() {
		return facematch;
	}

	public void setFacematch(boolean facematch) {
		this.facematch = facematch;
	}

	public String getFacematchScore() {
		return facematchScore;
	}

	public void setFacematchScore(String facematchScore) {
		this.facematchScore = facematchScore;
	}

	public String getProfileImageUrl() {
		return profileImageUrl;
	}

	public void setProfileImageUrl(String profileImageUrl) {
		this.profileImageUrl = profileImageUrl;
	}

	public String getAadharfrontImageUrl() {
		return aadharfrontImageUrl;
	}

	public void setAadharfrontImageUrl(String aadharfrontImageUrl) {
		this.aadharfrontImageUrl = aadharfrontImageUrl;
	}

	public String getAadharbackImageUrl() {
		return aadharbackImageUrl;
	}

	public void setAadharbackImageUrl(String aadharbackImageUrl) {
		this.aadharbackImageUrl = aadharbackImageUrl;
	}

}
