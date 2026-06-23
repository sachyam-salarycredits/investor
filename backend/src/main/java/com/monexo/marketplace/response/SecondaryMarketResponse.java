package com.monexo.marketplace.response;

public class SecondaryMarketResponse {

	public String statusCode;
	public String message;
	public DataSecondary data;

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

	public DataSecondary getData() {
		return data;
	}

	public void setData(DataSecondary data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "SecondaryMarketResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data + "]";
	}

}
