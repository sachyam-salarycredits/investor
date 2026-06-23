package com.monexo.response;

public class CashFreeOrderResponce {

	private String cf_order_id;
	private String order_id;
	private String entity;
	private String order_currency;
	private Double order_amount;
	private String order_expiry_time;
	private CustomerDetails Customer_details;
	private OrderMetaResponce order_meta;
	private String url;
	private String order_status;
	private String payment_session_id;

	public String getCf_order_id() {
		return cf_order_id;
	}

	public void setCf_order_id(String cf_order_id) {
		this.cf_order_id = cf_order_id;
	}

	public String getOrder_id() {
		return order_id;
	}

	public void setOrder_id(String order_id) {
		this.order_id = order_id;
	}

	public String getEntity() {
		return entity;
	}

	public void setEntity(String entity) {
		this.entity = entity;
	}

	public String getOrder_currency() {
		return order_currency;
	}

	public void setOrder_currency(String order_currency) {
		this.order_currency = order_currency;
	}

	

	public Double getOrder_amount() {
		return order_amount;
	}

	public void setOrder_amount(Double order_amount) {
		this.order_amount = order_amount;
	}

	public String getOrder_expiry_time() {
		return order_expiry_time;
	}

	public void setOrder_expiry_time(String order_expiry_time) {
		this.order_expiry_time = order_expiry_time;
	}

	public CustomerDetails getCustomer_details() {
		return Customer_details;
	}

	public void setCustomer_details(CustomerDetails customer_details) {
		Customer_details = customer_details;
	}

	public OrderMetaResponce getOrder_meta() {
		return order_meta;
	}

	public void setOrder_meta(OrderMetaResponce order_meta) {
		this.order_meta = order_meta;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}


	public String getPayment_session_id() {
		return payment_session_id;
	}

	public void setPayment_session_id(String payment_session_id) {
		this.payment_session_id = payment_session_id;
	}


	public String getOrder_status() {
		return order_status;
	}

	public void setOrder_status(String order_status) {
		this.order_status = order_status;
	}

}
