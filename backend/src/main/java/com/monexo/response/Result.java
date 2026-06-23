package com.monexo.response;

import java.util.List;


public class Result {
	private String pan;
	private String name;
	private String firstName;
	private String middleName;
	private String lastName;
	private String gender;
	private Boolean aadhaarLinked;
	private String aadhaarMatch;
	private String dob;
	private Address address;
	private String mobileNo;
	private String emailId;
	private List<ProfileMatch> profileMatch;
	private Boolean isKarza; 
	
	public String getPan() {
		return this.pan;
	}
	public void setPan(String pan) {
		this.pan = pan;
	}
	public String getName() {
		return this.name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getFirstName() {
		return this.firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getMiddleName() {
		return this.middleName;
	}
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	public String getLastName() {
		return this.lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getGender() {
		return this.gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public Boolean getAadhaarLinked() {
		return this.aadhaarLinked;
	}
	public void setAadhaarLinked(Boolean aadhaarLinked) {
		this.aadhaarLinked = aadhaarLinked;
	}
	public String getAadhaarMatch() {
		return this.aadhaarMatch;
	}
	public void setAadhaarMatch(String aadhaarMatch) {
		this.aadhaarMatch = aadhaarMatch;
	}
	public String getDob() {
		return this.dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public Address getAddress() {
		return this.address;
	}
	public void setAddress(Address address) {
		this.address = address;
	}
	public String getMobileNo() {
		return this.mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getEmailId() {
		return this.emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public List<ProfileMatch> getProfileMatch() {
		return this.profileMatch;
	}
	public void setProfileMatch(List<ProfileMatch> profileMatch) {
		this.profileMatch = profileMatch;
	}
	public Boolean getIsKarza() {
		return isKarza;
	}
	public void setIsKarza(Boolean isKarza) {
		this.isKarza = isKarza;
	}
	@Override
	public String toString() {
		return "Result [pan=" + pan + ", name=" + name + ", firstName=" + firstName + ", middleName=" + middleName
				+ ", lastName=" + lastName + ", gender=" + gender + ", aadhaarLinked=" + aadhaarLinked
				+ ", aadhaarMatch=" + aadhaarMatch + ", dob=" + dob + ", address=" + address + ", mobileNo=" + mobileNo
				+ ", emailId=" + emailId + ", profileMatch=" + profileMatch + ", isKarza=" + isKarza + "]";
	}



}
