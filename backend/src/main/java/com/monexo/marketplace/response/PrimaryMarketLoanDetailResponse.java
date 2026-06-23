package com.monexo.marketplace.response;

public class PrimaryMarketLoanDetailResponse {

	public String statusCode;
	public String message;
	public DataList data;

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

	public DataList getData() {
		return data;
	}

	public void setData(DataList data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "PrimaryMarketLoanDetailResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data
				+ "]";
	}

}
