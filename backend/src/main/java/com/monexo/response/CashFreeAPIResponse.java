package com.monexo.response;

public class CashFreeAPIResponse {

	private String status;
	private String message;
	private String cftoken;
	private String subCode;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getCftoken() {
		return cftoken;
	}

	public void setCftoken(String cftoken) {
		this.cftoken = cftoken;
	}

	public String getSubCode() {
		return this.subCode;
	}

	public void setSubCode(String subCode) {
		this.subCode = subCode;
	}

}
