package com.monexo.response;

import com.monexo.marketplace.response.DataLists;

public class StatementResponse {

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
		return "StatementResponse [statusCode=" + statusCode + ", message=" + message + ", data=" + data
				+ "]";
	}
	
	

}
