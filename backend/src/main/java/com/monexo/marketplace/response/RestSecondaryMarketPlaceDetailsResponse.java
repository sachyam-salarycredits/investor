package com.monexo.marketplace.response;

public class RestSecondaryMarketPlaceDetailsResponse {

	public String statusCode;
	public String message;
	public RestSecondaryMarketPlaceDetailsData data;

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

	public RestSecondaryMarketPlaceDetailsData getData() {
		return data;
	}

	public void setData(RestSecondaryMarketPlaceDetailsData data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "RestSecondaryMarketPlaceDetailsResponse [statusCode=" + statusCode + ", message=" + message + ", data="
				+ data + "]";
	}
	

}
