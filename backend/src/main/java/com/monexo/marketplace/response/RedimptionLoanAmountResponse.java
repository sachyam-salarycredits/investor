package com.monexo.marketplace.response;

public class RedimptionLoanAmountResponse {

	public String statusCode;
	public String message;
	public DataLists data;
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

	public DataLists getData() {
		return data;
	}

	public void setData(DataLists data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "RedimptionLoanAmountResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data
				+ "]";
	}
	

}
