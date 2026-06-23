package com.monexo.response;

import com.google.gson.Gson;

public class SalesForceTokenResponse {

	private String access_token;
	private String instance_url;
	private String id;
	private String token_type;
	private String issued_at;
	private String signature;

	public String getAccess_token() {
		return this.access_token;
	}

	public void setAccess_token(String access_token) {
		this.access_token = access_token;
	}

	public String getInstance_url() {
		return this.instance_url;
	}

	public void setInstance_url(String instance_url) {
		this.instance_url = instance_url;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getToken_type() {
		return this.token_type;
	}

	public void setToken_type(String token_type) {
		this.token_type = token_type;
	}

	public String getIssued_at() {
		return this.issued_at;
	}

	public void setIssued_at(String issued_at) {
		this.issued_at = issued_at;
	}

	public String getSignature() {
		return this.signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
	}

	@Override
	public String toString() {
		return "SalesForceTokenResponse JSON : "+new Gson().toJson(this);
	}
	

}
