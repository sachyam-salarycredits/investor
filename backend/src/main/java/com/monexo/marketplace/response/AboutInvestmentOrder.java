package com.monexo.marketplace.response;

public class AboutInvestmentOrder {

	public double tenor;
	public String status;
	public String rating;
	public double principalReceived;
	public double paymentReceivedTillDate;
	public Object monexoFees;
	public Object miscIncome;
	public double loanAmount;
	public double interestReceived;
	public double interestRate;
	public double balancePrincipalOS;

	public double getTenor() {
		return tenor;
	}

	public void setTenor(double tenor) {
		this.tenor = tenor;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}

	public double getPrincipalReceived() {
		return principalReceived;
	}

	public void setPrincipalReceived(double principalReceived) {
		this.principalReceived = principalReceived;
	}

	public double getPaymentReceivedTillDate() {
		return paymentReceivedTillDate;
	}

	public void setPaymentReceivedTillDate(double paymentReceivedTillDate) {
		this.paymentReceivedTillDate = paymentReceivedTillDate;
	}

	public Object getMonexoFees() {
		return monexoFees;
	}

	public void setMonexoFees(Object monexoFees) {
		this.monexoFees = monexoFees;
	}

	public Object getMiscIncome() {
		return miscIncome;
	}

	public void setMiscIncome(Object miscIncome) {
		this.miscIncome = miscIncome;
	}

	public double getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(double loanAmount) {
		this.loanAmount = loanAmount;
	}

	public double getInterestReceived() {
		return interestReceived;
	}

	public void setInterestReceived(double interestReceived) {
		this.interestReceived = interestReceived;
	}

	public double getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(double interestRate) {
		this.interestRate = interestRate;
	}

	public double getBalancePrincipalOS() {
		return balancePrincipalOS;
	}

	public void setBalancePrincipalOS(double balancePrincipalOS) {
		this.balancePrincipalOS = balancePrincipalOS;
	}

	@Override
	public String toString() {
		return "AboutInvestmentOrder [tenor=" + tenor + ", status=" + status + ", rating=" + rating
				+ ", principalReceived=" + principalReceived + ", paymentReceivedTillDate=" + paymentReceivedTillDate
				+ ", monexoFees=" + monexoFees + ", miscIncome=" + miscIncome + ", loanAmount=" + loanAmount
				+ ", interestReceived=" + interestReceived + ", interestRate=" + interestRate + ", balancePrincipalOS="
				+ balancePrincipalOS + "]";
	}
	
	

}
