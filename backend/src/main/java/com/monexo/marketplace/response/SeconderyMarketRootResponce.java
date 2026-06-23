package com.monexo.marketplace.response;

public class SeconderyMarketRootResponce {
	public String statusCode;
	public String message;
	public SeconderyMarketDataa data;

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

	public SeconderyMarketDataa getData() {
		return data;
	}

	public void setData(SeconderyMarketDataa data) {
		this.data = data;
	}

}
