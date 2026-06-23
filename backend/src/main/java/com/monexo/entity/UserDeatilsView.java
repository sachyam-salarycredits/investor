package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
@Entity
@Table(name ="userdeatils_view")
public class UserDeatilsView {
	
	@Id
	@Column(name ="customer_id")
	private String customerId;

	@Column(name ="aadhar_number")
	private String aadharNumber;
	
	 @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss Z")
	 private Date date = new Date();
	
	@Column(name ="email")
	private String email;
	
	@Column(name ="otp")
	private String otp;
	
	@Column(name ="phone_number")
	private String phoneNumber;
    
	@Column(name ="aadhar_linked")
	private Boolean aadharLinked;
	
	@Column(name ="aadhar_match")
	private String aadharMatch;
	
	@Column(name ="pan")
	private String pan;
	
	@Column(name ="building_name")
	private String buildingName;
	
	@Column(name ="city")
	private String city;
	
	@Column(name ="country")
	private String country;
	
	 @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss Z")
	 private Date dob = new Date();
	
	
	@Column(name ="first_name")
	private String firstName;
	
	@Column(name ="full_name")
	private String fullName;
	
	@Column(name ="gender")
	private String gender;
	
	@Column(name ="last_name")
	private String lastName;
	
	@Column(name ="locality")
	private String locality;
	
	@Column(name ="middle_name")
	private String middleName;
	
	@Column(name ="mobile")
	private String mobile;
	
	@Column(name ="pincode")
	private String pinCode;
	
	@Column(name ="state")
	private String state;
	
	@Column(name ="street_name")
	private String streetName;
	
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

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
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

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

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


}
