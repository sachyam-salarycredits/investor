package com.monexo.request;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;

import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignUpRequest {

	@NotEmpty(message = "PAN should not be null or empty")
	private String pan;

	@NotEmpty(message = "Fullname should not be null or empty")
	private String fullName;

	@NotEmpty(message = "Email should not be null or empty")
	@Email
	private String email;

	@NotEmpty(message = "Phoneno should not be null or empty")
	private String phoneNo;

	@NotEmpty(message = "AadharNumber should not be null or empty")
	private String aadharNumber;

	private String userType;
	
	private String referBy;
	
	private String gender;
	
	@Override
	public String toString() {
		return "SignUpRequest JSON : "+new Gson().toJson(this);
	}
	
}
