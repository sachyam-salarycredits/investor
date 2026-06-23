package com.monexo.request;

import javax.validation.constraints.NotEmpty;

import com.google.gson.Gson;

public class MipRequest {
	
	@NotEmpty(message = "customerId should not be empty")
	private String customerId;
	
	@NotEmpty(message = "mipPartnerId should not be empty")
	private String mipPartnerId;
	
	
	@NotEmpty(message = "mipOptionId should not be empty")
	private Integer mipOptionId;
	

	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	
	public String getMipPartnerId() {
		return mipPartnerId;
	}
	public void setMipPartnerId(String mipPartnerId) {
		this.mipPartnerId = mipPartnerId;
	}
	
	public Integer getMipOptionId() {
		return mipOptionId;
	}
	public void setMipOptionId(Integer mipOptionId) {
		this.mipOptionId = mipOptionId;
	}
	@Override
	public String toString() {
		return "MipRequest :"+new Gson().toJson(this);
	}
	
}
