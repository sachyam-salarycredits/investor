package com.monexo.marketplace.request;

import com.google.gson.Gson;

public class MarketLoanCheckOutRequest {

	public String customerId;
	public String contract;
    public String loanAmount;
    public String monaxoRating;
    public String interestRate;
    public String tenor;
    public String yourFunding;
    public String ipAddress;
    public String ip;
   

	public String getCustomerId() {
		return customerId;
	}
	
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public MarketLoanCheckOutRequest() {
		super();
	}

	public String getContract() {
		return contract;
	}

	public void setContract(String contract) {
		this.contract = contract;
	}

	public String getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(String loanAmount) {
		this.loanAmount = loanAmount;
	}

	public String getMonaxoRating() {
		return monaxoRating;
	}

	public void setMonaxoRating(String monaxoRating) {
		this.monaxoRating = monaxoRating;
	}

	public String getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(String interestRate) {
		this.interestRate = interestRate;
	}

	public String getTenor() {
		return tenor;
	}

	public void setTenor(String tenor) {
		this.tenor = tenor;
	}

	public String getYourFunding() {
		return yourFunding;
	}

	public void setYourFunding(String yourFunding) {
		this.yourFunding = yourFunding;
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
		return "MarketLoanCheckOutRequest JSON: "+new Gson().toJson(this);
	}
	
	
	
	
	

}
