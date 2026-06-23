package com.monexo.request;

import javax.validation.constraints.NotEmpty;

public class HyperverseTokenRequest {

	@NotEmpty(message = "appId should not be null or empty")
	private String appId;
	
	@NotEmpty(message = "appKey should not be null or empty")
	private String appKey;
	
	@NotEmpty(message = "expiry should not be null or empty")
	private Integer expiry;

	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

	public String getAppKey() {
		return appKey;
	}

	public void setAppKey(String appKey) {
		this.appKey = appKey;
	}

	public Integer getExpiry() {
		return expiry;
	}

	public void setExpiry(Integer expiry) {
		this.expiry = expiry;
	}

	@Override
	public String toString() {
		return "HyperverseTokenRequest [appId=" + appId + ", appKey=" + appKey + ", expiry=" + expiry + "]";
	}

}
