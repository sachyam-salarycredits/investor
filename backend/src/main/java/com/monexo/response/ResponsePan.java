package com.monexo.response;

public class ResponsePan {

	private String mobile;
	private String email;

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

	public ResponsePan(String mobile, String email) {
		super();
		this.mobile = mobile;
		this.email = email;
	}

	
	
}
