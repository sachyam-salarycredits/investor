package com.monexo.response;

public class SalesforceMarketResponsePacket <T>{

	private String statusMessage;
	private String statusCode;
	private T data;
	
	public SalesforceMarketResponsePacket() {
	}

	public SalesforceMarketResponsePacket(T t, String statusCode, String message) {
		this.data = t;
		this.statusCode = statusCode;
		this.statusMessage = message;
	}

	public String getStatusMessage() {
		return statusMessage;
	}

	public void setStatusMessage(String statusMessage) {
		this.statusMessage = statusMessage;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "SalesforceMarketResponsePacket [statusMessage=" + statusMessage + ", statusCode=" + statusCode
				+ ", data=" + data + "]";
	}
	
	
	
}
