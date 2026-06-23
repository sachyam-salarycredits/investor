package com.monexo.response;

import com.monexo.enm.OrderStatus;

public class FundsTransferResponse {

	private String ifsc;
	private String accountNumber;
	private String paymentMode;
	private String amount;
	private String paymentStatus;
	private String upiId;
	private String orderId;

	public FundsTransferResponse(String ifsc, String accountNumber, String paymentMode, String amount,
			OrderStatus orderStaus, String upiId, String orderId) {
		super();
		this.ifsc = ifsc;
		this.accountNumber = accountNumber;
		this.paymentMode = paymentMode;
		this.amount = amount;
		this.paymentStatus = orderStaus.name();
		this.upiId = upiId;
		this.orderId = orderId;
	}

	public String getIfsc() {
		return ifsc;
	}

	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String upiId) {
		this.upiId = upiId;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

}
