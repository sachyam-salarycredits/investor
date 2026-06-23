package com.monexo.response;

import com.google.gson.Gson;

public class SalesForceResponsePacket {
	private String StatusMessage;
	private String StatusCode;
	private Object data;
	
	private SalesForceResponsePacket() {}

	public SalesForceResponsePacket(String msg,String code) {
		this.StatusMessage = msg;
		this.StatusCode = code;
	}
	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public String getStatusMessage() {
		return StatusMessage;
	}

	public void setStatusMessage(String statusMessage) {
		StatusMessage = statusMessage;
	}

	public String getStatusCode() {
		return StatusCode;
	}

	public void setStatusCode(String statusCode) {
		StatusCode = statusCode;
	}

	
	@Override
	public String toString() {
		return "SalesForceResponsePacket  JSON = "+new Gson().toJson(this);
	}
	
}
