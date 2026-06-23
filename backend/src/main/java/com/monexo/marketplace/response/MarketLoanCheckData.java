package com.monexo.marketplace.response;

public class MarketLoanCheckData {

	public Object yourFunding;
	public Object tenor;
	public Object monaxoRating;
	public double loanAmount;
	public Object interestRate;
	public String contract;

	public Object getYourFunding() {
		return yourFunding;
	}

	public void setYourFunding(Object yourFunding) {
		this.yourFunding = yourFunding;
	}

	public Object getTenor() {
		return tenor;
	}

	public void setTenor(Object tenor) {
		this.tenor = tenor;
	}

	public Object getMonaxoRating() {
		return monaxoRating;
	}

	public void setMonaxoRating(Object monaxoRating) {
		this.monaxoRating = monaxoRating;
	}

	public double getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(double loanAmount) {
		this.loanAmount = loanAmount;
	}

	public Object getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(Object interestRate) {
		this.interestRate = interestRate;
	}

	public String getContract() {
		return contract;
	}

	public void setContract(String contract) {
		this.contract = contract;
	}

	@Override
	public String toString() {
		return "MarketLoanCheckData [yourFunding=" + yourFunding + ", tenor=" + tenor + ", monaxoRating=" + monaxoRating
				+ ", loanAmount=" + loanAmount + ", interestRate=" + interestRate + ", contract=" + contract + "]";
	}
	
	

}
