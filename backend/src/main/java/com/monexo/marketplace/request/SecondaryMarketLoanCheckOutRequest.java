package com.monexo.marketplace.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.Gson;

public class SecondaryMarketLoanCheckOutRequest {

	public String contract;
	@JsonProperty("OnSale")
	public boolean onSale;
	public String customerId;
	public String investorId;
	
	public String ipAddress;
	public String ip;
	

	public String getContract() {
		return contract;
	}

	public void setContract(String contract) {
		this.contract = contract;
	}

	public boolean isOnSale() {
		return onSale;
	}

	public void setOnSale(boolean onSale) {
		this.onSale = onSale;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getInvestorId() {
		return investorId;
	}

	public void setInvestorId(String investorId) {
		this.investorId = investorId;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	@Override
	public String toString() {
		return "SecondaryMarketLoanCheckOutRequest JSON : "+new Gson().toJson(this);
	}
	
	
	
	

}
