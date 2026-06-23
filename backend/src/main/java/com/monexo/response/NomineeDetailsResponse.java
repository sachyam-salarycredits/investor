package com.monexo.response;

import java.util.Date;

public class NomineeDetailsResponse {

	private String nomineeFullName;
	private String address;
	private String city;
	private Date date;
	private String pincode;
	private String relationship;
	private String state;

	public NomineeDetailsResponse(String nomineeFullName, String address, String city, Date date, String pincode,
			String relationship, String state) {
		super();
		this.nomineeFullName = nomineeFullName;
		this.address = address;
		this.city = city;
		this.date = date;
		this.pincode = pincode;
		this.relationship = relationship;
		this.state = state;
	}

	public String getNomineeFullName() {
		return nomineeFullName;
	}

	public void setNomineeFullName(String nomineeFullName) {
		this.nomineeFullName = nomineeFullName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

}
