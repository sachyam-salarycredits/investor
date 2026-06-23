package com.monexo.marketplace.response;

public class Repayment {

	public String transationId;
	public String repaymentDate;
	public double principalReceived;
	public double paidByBorrower;
	public double netAmount;
	public double monexoFee;
	public double miscIncome;
	public String interest;

	public String getTransationId() {
		return transationId;
	}

	public void setTransationId(String transationId) {
		this.transationId = transationId;
	}

	public String getRepaymentDate() {
		return repaymentDate;
	}

	public void setRepaymentDate(String repaymentDate) {
		this.repaymentDate = repaymentDate;
	}

	public double getPrincipalReceived() {
		return principalReceived;
	}

	public void setPrincipalReceived(double principalReceived) {
		this.principalReceived = principalReceived;
	}

	public double getPaidByBorrower() {
		return paidByBorrower;
	}

	public void setPaidByBorrower(double paidByBorrower) {
		this.paidByBorrower = paidByBorrower;
	}

	public double getNetAmount() {
		return netAmount;
	}

	public void setNetAmount(double netAmount) {
		this.netAmount = netAmount;
	}

	public double getMonexoFee() {
		return monexoFee;
	}

	public void setMonexoFee(double monexoFee) {
		this.monexoFee = monexoFee;
	}

	public double getMiscIncome() {
		return miscIncome;
	}

	public void setMiscIncome(double miscIncome) {
		this.miscIncome = miscIncome;
	}

	public String getInterest() {
		return interest;
	}

	public void setInterest(String interest) {
		this.interest = interest;
	}

}
