package com.monexo.marketplace.response;

public class FundTrasferResponse {

	public String statusCode;
	public String message;
	public Data data;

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

	public Data getData() {
		return data;
	}

	public void setData(Data data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "FundTrasferResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data + "]";
	}

}
