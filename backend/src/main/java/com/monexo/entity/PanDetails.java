package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.google.gson.Gson;

@Entity
@Table(name = "PAN_DETAILS")
public class PanDetails {

	@Id
	@Column(name = "PAN_ID")
	private String pan;

	@Column(name = "FIRST_NAME")
	private String firstName;

	@Column(name = "MIDDLE_NAME")
	private String middleName;

	@Column(name = "LAST_NAME")
	private String lastName;

	@Column(name = "FULL_NAME")
	private String fullName;

	@Column(name = "`GENDER`")
	private String gender;

	@Column(name = "AADHAR_LINKED")
	private Boolean aadharLinked;

	@Column(name = "AADHAR_MATCH")
	private String aadharMatch;

	@Column(name = "aadhar_number")
	private String aadharNumber;
	
	
	@Column(name = "`DOB`")
	private String dob;

	@Column(name = "BUILDING_NAME")
	private String buildingName;

	@Column(name = "LOCALITY")
	private String locality;

	@Column(name = "STREET_NAME")
	private String streetName;

	@Column(name = "PINCODE")
	private String pinCode;

	@Column(name = "CITY")
	private String city;

	@Column(name = "`STATE`")
	private String state;

	@Column(name = "`COUNTRY`")
	private String country;

	@Column(name = "`MOBILE`")
	private String mobile;

	@Column(name = "`EMAIL`")
	private String email;

	@Column(name = "`otp`")
	private String otp;

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`expire_at`")
	private Date expireAt;
	
	@Column(name = "`isKarza`")
	private Boolean isKarza;
	
	private boolean isRegistered;
	
	private String typeOfHolder;

	public String getPan() {
		return this.pan;
	}

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public void setPan(String pan) {
		this.pan = pan;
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

	public String getFullName() {
		return this.fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getGender() {
		return this.gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Boolean getAadharLinked() {
		return this.aadharLinked;
	}

	public void setAadharLinked(Boolean aadharLinked) {
		this.aadharLinked = aadharLinked;
	}

	public String getAadharMatch() {
		return this.aadharMatch;
	}

	public void setAadharMatch(String aadharMatch) {
		this.aadharMatch = aadharMatch;
	}

	

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getBuildingName() {
		return this.buildingName;
	}

	public void setBuildingName(String buildingName) {
		this.buildingName = buildingName;
	}

	public String getLocality() {
		return this.locality;
	}

	public void setLocality(String locality) {
		this.locality = locality;
	}

	public String getStreetName() {
		return this.streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getPinCode() {
		return this.pinCode;
	}

	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}

	public String getCity() {
		return this.city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return this.state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return this.country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getMobile() {
		return this.mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return this.email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	
	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}
	
	public Date getExpireAt() {
		return expireAt;
	}

	public void setExpireAt(Date expireAt) {
		this.expireAt = expireAt;
	}
	public Boolean getIsKarza() {
		return isKarza;
	}

	public void setIsKarza(Boolean isKarza) {
		this.isKarza = isKarza;
	}

	public boolean getIsRegistered() {
		return isRegistered;
	}

	public void setIsRegistered(boolean isRegistered) {
		this.isRegistered = isRegistered;
	}

	public String getTypeOfHolder() {
		return typeOfHolder;
	}

	public void setTypeOfHolder(String typeOfHolder) {
		this.typeOfHolder = typeOfHolder;
	}

	@Override
	public String toString() {
		return "PanDetails JSON : "+new Gson().toJson(this);
	}

	

}
