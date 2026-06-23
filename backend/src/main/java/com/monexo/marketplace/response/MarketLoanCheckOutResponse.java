package com.monexo.marketplace.response;

import java.util.ArrayList;

public class MarketLoanCheckOutResponse {
	 public String statusCode;
	    public String message;
	    public ArrayList<MarketLoanCheckData> data;

	public MarketLoanCheckOutResponse() {
		super();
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

	public ArrayList<MarketLoanCheckData> getData() {
		return data;
	}

	public void setData(ArrayList<MarketLoanCheckData> data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "MarketLoanCheckOutResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data + "]";
	}
	

}
