package com.monexo.marketplace.request;

import com.google.gson.Gson;

public class RedimptionLoanUpdateRequest {

	public int totalAmount;
	public String d_Date;
	public String contractId;
	public String customerId;
	public String ip;

	public int getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(int totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getD_Date() {
		return d_Date;
	}

	public void setD_Date(String d_Date) {
		this.d_Date = d_Date;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	@Override
	public String toString() {
		return "RedimptionLoanUpdateRequest JSON:"+new Gson().toJson(this);
	}
	
	

}
