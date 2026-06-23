package com.monexo.marketplace.response;

public class PrimaryMarketLoansResponse {
	public String statusCode;
	public String message;
	public DataPrimary data;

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

	public DataPrimary getData() {
		return data;
	}

	public void setData(DataPrimary data) {
		this.data = data;
	}

}
