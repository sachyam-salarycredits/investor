package com.monexo.request;

import com.google.gson.Gson;

public class CommonRequest {
	

	private String customerId;
	private boolean enable;
	private boolean mipFlag;
	
	
	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public boolean isEnable() {
		return enable;
	}

	public void setEnable(boolean enable) {
		this.enable = enable;
	}

	public boolean isMipFlag() {
		return mipFlag;
	}

	public void setMipFlag(boolean mipFlag) {
		this.mipFlag = mipFlag;
	}

	@Override
	public String toString() {
		return "CommonRequest JSON : "+new Gson().toJson(this);
	}
	

}
