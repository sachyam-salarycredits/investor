package com.monexo.response;

import com.google.gson.Gson;

public class ResponsePacket<T> {

	private String statusCode;
	private String message;
	private T data;
	private Object sfLogs; 

	public ResponsePacket() {
	}

	public ResponsePacket(T t, String statusCode, String message) {
		this.data = t;
		this.statusCode = statusCode;
		this.message = message;
	}

	
	public Object getSfLogs() {
		return sfLogs;
	}

	public void setSfLogs(Object sfLogs) {
		this.sfLogs = sfLogs;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "ResponsePacket : "+new Gson().toJson(this);
	}

}
