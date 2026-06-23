package com.monexo.request;

import com.google.gson.Gson;

public class Withdrawal {
	private String customerId;
	private Double amount;
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	@Override
	public String toString() {
		return "Withdrawal JSON : "+new Gson().toJson(this);
	}
	

}
