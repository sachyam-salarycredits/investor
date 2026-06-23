package com.monexo.response;

import java.util.Date;

public class PanDTO {
	private String pan;

	private String firstName;

	private String middleName;

	private String lastName;

	private String fullName;

	private String gender;

	private Boolean aadharLinked;

	private String aadharMatch;

	private Date dob;

	private String buildingName;

	private String locality;

	private String streetName;

	private String pinCode;

	private String city;

	private String state;

	private String country;

	private String mobile;

	private String email;

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Boolean getAadharLinked() {
		return aadharLinked;
	}

	public void setAadharLinked(Boolean aadharLinked) {
		this.aadharLinked = aadharLinked;
	}

	public String getAadharMatch() {
		return aadharMatch;
	}

	public void setAadharMatch(String aadharMatch) {
		this.aadharMatch = aadharMatch;
	}

	public Date getDob() {
		return dob;
	}

	public void setDob(Date dob) {
		this.dob = dob;
	}

	public String getBuildingName() {
		return buildingName;
	}

	public void setBuildingName(String buildingName) {
		this.buildingName = buildingName;
	}

	public String getLocality() {
		return locality;
	}

	public void setLocality(String locality) {
		this.locality = locality;
	}

	public String getStreetName() {
		return streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getPinCode() {
		return pinCode;
	}

	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public PanDTO(String pan, String firstName, String middleName) {
		super();
		this.pan = pan;
		this.firstName = firstName;
		this.middleName = middleName;
	}
	

}
