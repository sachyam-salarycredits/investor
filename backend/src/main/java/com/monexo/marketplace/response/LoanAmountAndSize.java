package com.monexo.marketplace.response;

public class LoanAmountAndSize {

	public double totalLoanAmount;
	public int numberOfLoan;

	public double getTotalLoanAmount() {
		return totalLoanAmount;
	}

	public void setTotalLoanAmount(double totalLoanAmount) {
		this.totalLoanAmount = totalLoanAmount;
	}

	public int getNumberOfLoan() {
		return numberOfLoan;
	}

	public void setNumberOfLoan(int numberOfLoan) {
		this.numberOfLoan = numberOfLoan;
	}

	@Override
	public String toString() {
		return "LoanAmountAndSize [totalLoanAmount=" + totalLoanAmount + ", numberOfLoan=" + numberOfLoan + "]";
	}
	

}
