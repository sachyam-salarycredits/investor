package com.monexo.marketplace.response;

public class SecondaryMarketLoanData {

	public Object tenor;
	public Object status;
	public Object rating;
	public Object principalRecieved;
	public Object paymentRecievedTillDate;
	public boolean onSale;
	public Object loanAmount;
	public Object interestRecieved;
	public Object interestRate;
	public String contract;
	public Object balancePrincipalOutstanding;

	public Object getTenor() {
		return tenor;
	}

	public void setTenor(Object tenor) {
		this.tenor = tenor;
	}

	public Object getStatus() {
		return status;
	}

	public void setStatus(Object status) {
		this.status = status;
	}

	public Object getRating() {
		return rating;
	}

	public void setRating(Object rating) {
		this.rating = rating;
	}

	public Object getPrincipalRecieved() {
		return principalRecieved;
	}

	public void setPrincipalRecieved(Object principalRecieved) {
		this.principalRecieved = principalRecieved;
	}

	public Object getPaymentRecievedTillDate() {
		return paymentRecievedTillDate;
	}

	public void setPaymentRecievedTillDate(Object paymentRecievedTillDate) {
		this.paymentRecievedTillDate = paymentRecievedTillDate;
	}

	public boolean isOnSale() {
		return onSale;
	}

	public void setOnSale(boolean onSale) {
		this.onSale = onSale;
	}

	public Object getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(Object loanAmount) {
		this.loanAmount = loanAmount;
	}

	public Object getInterestRecieved() {
		return interestRecieved;
	}

	public void setInterestRecieved(Object interestRecieved) {
		this.interestRecieved = interestRecieved;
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

	public Object getBalancePrincipalOutstanding() {
		return balancePrincipalOutstanding;
	}

	public void setBalancePrincipalOutstanding(Object balancePrincipalOutstanding) {
		this.balancePrincipalOutstanding = balancePrincipalOutstanding;
	}

	@Override
	public String toString() {
		return "SecondaryMarketLoanData [tenor=" + tenor + ", status=" + status + ", rating=" + rating
				+ ", principalRecieved=" + principalRecieved + ", paymentRecievedTillDate=" + paymentRecievedTillDate
				+ ", onSale=" + onSale + ", loanAmount=" + loanAmount + ", interestRecieved=" + interestRecieved
				+ ", interestRate=" + interestRate + ", contract=" + contract + ", balancePrincipalOutstanding="
				+ balancePrincipalOutstanding + "]";
	}
	
	

}
