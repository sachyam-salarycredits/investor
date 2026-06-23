package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;

import org.springframework.format.annotation.DateTimeFormat;

import com.google.gson.Gson;
@Entity
@Table(name = "nominee_details")
public class NomineeDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@NotEmpty(message = "customerid should not be null or empty")
	@Column(name = "customer_id",nullable = false,unique = true)
	private String customerId;
	
	@NotEmpty(message = "nominee_full_name should not be null or empty")
	@Column(name = "nominee_full_name")
	private String nomineeFullName;

//	@NotEmpty(message = "date should not be null or empty")
	@Column(name = "`date`")
	@DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
	private String dob;
	
	@Column(name = "panNumber")
	private String panNumber;

	@NotEmpty(message = "address should not be null or empty")
	@Column(name = "address")
	private String address;

	@NotEmpty(message = "pincode should not be null or empty")
	@Column(name = "pincode")
	private String pincode;

	@NotEmpty(message = "city should not be null or empty")
	@Column(name = "city")
	private String city;

	@NotEmpty(message = "state should not be null or empty")
	@Column(name = "state")
	private String state;

	@NotEmpty(message = "relationship should not be null or empty")
	@Column(name = "relationship")
	private String relationship;


	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getNomineeFullName() {
		return nomineeFullName;
	}

	public void setNomineeFullName(String nomineeFullName) {
		this.nomineeFullName = nomineeFullName;
	}

	
 
	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getPanNumber() {
		return panNumber;
	}

	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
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

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "NomineeDetails JSON : "+new Gson().toJson(this);
	}


	
}

