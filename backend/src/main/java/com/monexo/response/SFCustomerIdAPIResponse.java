package com.monexo.response;

public class SFCustomerIdAPIResponse {

	private String StatusMessage;
	private String StatusCode;
	private String CustomerId;

	public String getStatusMessage() {
		return this.StatusMessage;
	}

	public void setStatusMessage(String StatusMessage) {
		this.StatusMessage = StatusMessage;
	}

	public String getStatusCode() {
		return this.StatusCode;
	}

	public void setStatusCode(String StatusCode) {
		this.StatusCode = StatusCode;
	}

	public String getCustomerId() {
		return this.CustomerId;
	}

	public void setCustomerId(String CustomerId) {
		this.CustomerId = CustomerId;
	}

	@Override
	public String toString() {
		return "SFCustomerIdAPIResponse [StatusMessage=" + StatusMessage + ", StatusCode=" + StatusCode
				+ ", CustomerId=" + CustomerId + "]";
	}

}
