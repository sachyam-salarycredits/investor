package com.monexo.request;

import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class SFCustomerIdAPIRequest {

	private String PanNumber;
	private String Email;
	private String Phone;
	private String LastName;
	private String FirstName;
	private String Name;
	private String MiddleName;
	private String gender;
	private String dob;
	private String tc;
	private int age;
	private String flatNo;
	private String doorNo;
	private String pincode;
	private String city;
	private String state;
	private String aadharNumber;
	private String ip;
	private String user_type;
	private String referBy;
	
	@Override
	public String toString() {
		return "SFCustomerIdAPIRequest JSON : "+ new Gson().toJson(this);
	}
	
}
