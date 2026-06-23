package com.monexo.marketplace.response;

import java.util.ArrayList;

public class SecondaryMarketLoanResponse {

	public String statusCode;
	public String message;
	public ArrayList<SecondaryMarketLoanData> data;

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

	public ArrayList<SecondaryMarketLoanData> getData() {
		return data;
	}

	public void setData(ArrayList<SecondaryMarketLoanData> data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "SecondaryMarketLoanResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data
				+ "]";
	}
	

}
