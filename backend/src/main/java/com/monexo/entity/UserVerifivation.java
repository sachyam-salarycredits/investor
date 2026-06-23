package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Id;


public class UserVerifivation {
	@Id
	private int id;
	
	@Column(name ="MOBILE_NO")
	private String mobileNO;
	
	@Column(name ="OTP")
	private String otp;
	

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getMobileNO() {
		return mobileNO;
	}

	public void setMobileNO(String mobileNO) {
		this.mobileNO = mobileNO;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}
	

}
