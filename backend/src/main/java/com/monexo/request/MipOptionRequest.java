package com.monexo.request;

import com.google.gson.Gson;

public class MipOptionRequest {
	private String customerId;
	private String IntrestPercent;
	private String mipPartnerId;
	
	public MipOptionRequest() {}
	public MipOptionRequest(String customerId, String intrestPercent,String mipPartnerId) {
		this.customerId = customerId;
		this.IntrestPercent = intrestPercent;
		this.mipPartnerId = mipPartnerId;
	}
	
	
	public String getMipPartnerId() {
		return mipPartnerId;
	}
	public void setMipPartnerId(String mipPartnerId) {
		this.mipPartnerId = mipPartnerId;
	}
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public String getIntrestPercent() {
		return IntrestPercent;
	}
	public void setIntrestPercent(String intrestPercent) {
		IntrestPercent = intrestPercent;
	}
	@Override
	public String toString() {
		return "MIP SF Request JSON :: "+new Gson().toJson(this);
	}
		
	
}
