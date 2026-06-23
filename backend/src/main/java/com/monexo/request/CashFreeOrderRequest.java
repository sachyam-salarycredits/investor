package com.monexo.request;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Null;

import com.google.gson.Gson;

public class CashFreeOrderRequest {
	
	@Null(message = "order_amount should not be nul ")
	private Double order_amount;
	
	private String ifscCode;
	private String ip;
	
	@NotEmpty(message = "order_currency should not be null or empty")
	private String order_currency;
	
	private String order_expiry_time;
	
	private CustomerDetails customer_details;
	
	private OrderMeta order_meta;
	
	
	
	public String getIp() {
		return ip;
	}




	public void setIp(String ip) {
		this.ip = ip;
	}




	public Double getOrder_amount() {
		return order_amount;
	}




	public String getIfscCode() {
		return ifscCode;
	}




	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}




	public void setOrder_amount(Double order_amount) {
		this.order_amount = order_amount;
	}

	public String getOrder_currency() {
		return order_currency;
	}

	public void setOrder_currency(String order_currency) {
		this.order_currency = order_currency;
	}

	public String getOrder_expiry_time() {
		return order_expiry_time;
	}

	public void setOrder_expiry_time(String order_expiry_time) {
		this.order_expiry_time = order_expiry_time;
	}

	public CustomerDetails getCustomer_details() {
		return customer_details;
	}

	public void setCustomer_details(CustomerDetails customer_details) {
		this.customer_details = customer_details;
	}

	public OrderMeta getOrder_meta() {
		return order_meta;
	}

	public void setOrder_meta(OrderMeta order_meta) {
		this.order_meta = order_meta;
	}

	@Override
	public String toString() {
		return "CashFreeOrderRequest JSON :: "+new Gson().toJson(this);
	}

	
}
