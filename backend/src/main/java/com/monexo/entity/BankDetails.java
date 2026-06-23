package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import com.google.gson.Gson;

@Entity
@Table(name = "BANKS_DATA")
public class BankDetails {
	
	@Id
	@Column(name = "IFSC")
	private String ifscCode;

	@Column(name = "BANK")
	private String bankName;
	
	@Column(name = "BRANCH")
	private String branch;
	
	@Column(name = "ADDRESS")
	private String address;
	
	@Column(name = "CITY1") 
	private String city1;
	
	@Column(name = "CITY2")
	private String city2;
	
	@Column(name = "STATE")
	private String state;
	
	@Column(name = "STD_CODE")
	private String stdCode;
	
	@Column(name = "PHONE")
	private String phone;

	@Column(name = "bank_code")
	private String bankCode;
	
	
	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getIfscCode() {
		return this.ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	public String getBankName() {
		return this.bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getBranch() {
		return this.branch;
	}

	public void setBranch(String branch) {
		this.branch = branch;
	}

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity1() {
		return this.city1;
	}

	public void setCity1(String city1) {
		this.city1 = city1;
	}

	public String getCity2() {
		return this.city2;
	}

	public void setCity2(String city2) {
		this.city2 = city2;
	}

	public String getState() {
		return this.state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getStdCode() {
		return this.stdCode;
	}

	public void setStdCode(String stdCode) {
		this.stdCode = stdCode;
	}

	public String getPhone() {
		return this.phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	@Override
	public String toString() {
		return "BankDetails JSON : "+new Gson().toJson(this);
	}
	
}
