package com.monexo.request;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

public class CashFreeRequest {

	@NotEmpty(message = "ifscCode should not be null or empty")
	private String ifscCode;
	
	@NotEmpty(message = "orderAmount should not be null or empty")
	@Size(min = 1, message = "Amount must be greater than 0")
	private int orderAmount;
	
	@NotEmpty(message = "orderCurrency should not be null or empty")
	private String orderCurrency;
	
	@NotEmpty(message = "customerId should not be null or empty")
	private String customerId;

	public String getCustomerId() {
		return this.customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getIfscCode() {
		return this.ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	public int getOrderAmount() {
		return this.orderAmount;
	}

	public void setOrderAmount(int orderAmount) {
		this.orderAmount = orderAmount;
	}

	public String getOrderCurrency() {
		return this.orderCurrency;
	}

	public void setOrderCurrency(String orderCurrency) {
		this.orderCurrency = orderCurrency;
	}

}
