package com.monexo.response;

public class KarzaResponse {
	private String requestId;
	private String statusCode;
	private Result result;
	public String getRequestId() {
		return this.requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	public String getStatusCode() {
		return this.statusCode;
	}
	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}
	public Result getResult() {
		return this.result;
	}
	public void setResult(Result result) {
		this.result = result;
	}
	@Override
	public String toString() {
		return "KarzaResponse [requestId=" + requestId + ", statusCode=" + statusCode + ", result=" + result + "]";
	}


}
