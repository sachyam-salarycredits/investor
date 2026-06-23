package com.monexo.response;

public class CashFreeResponse {

	private int orderId;
	private String cftoken;
	private String bankCode;
	private String orderStaus;
	

	public String getOrderStaus() {
		return orderStaus;
	}

	public void setOrderStaus(String orderStaus) {
		this.orderStaus = orderStaus;
	}

	public int getOrderId() {
		return this.orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public String getCftoken() {
		return this.cftoken;
	}

	public void setCftoken(String cftoken) {
		this.cftoken = cftoken;
	}

	public String getBankCode() {
		return this.bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

}
