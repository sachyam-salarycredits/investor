package com.monexo.request;

import com.google.gson.Gson;

public class PennyDropAPIRequest {

	private PennydropPaymentTransactionRequest paymentTransactionReq;

	public PennydropPaymentTransactionRequest getPaymentTransactionReq() {
		return this.paymentTransactionReq;
	}

	public void setPaymentTransactionReq(PennydropPaymentTransactionRequest paymentTransactionReq) {
		this.paymentTransactionReq = paymentTransactionReq;
	}

	@Override
	public String toString() {
		return "PennyDropAPIRequest JSON : "+new Gson().toJson(this);
	}
	
	

}
