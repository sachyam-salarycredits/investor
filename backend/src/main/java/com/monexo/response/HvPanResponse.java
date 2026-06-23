package com.monexo.response;

public class HvPanResponse {
	
	private String msg;
	private String status;
	private Result result;

	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Result getResult() {
		return result;
	}
	public void setResult(Result result) {
		this.result = result;
	}
	
	@Override
	public String toString() {
		return "HypervergeResponse [msg=" + msg + ", status=" + status + ", result=" + result + "]";
	}
}
