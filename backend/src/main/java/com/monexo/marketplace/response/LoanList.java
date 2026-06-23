package com.monexo.marketplace.response;

public class LoanList {

	public double tenor;
	public double returnAmount;
	public String productName;
	public double loanAmount;
	public double lenderXIRR;
	public String frequency;
	public String contract;
	public String category;
	public double alreadyFundedAmount;
	public boolean alreadyFunded;
	public double alreadyCommitedAmount;

	public double getAlreadyFundedAmount() {
		return alreadyFundedAmount;
	}

	public void setAlreadyFundedAmount(double alreadyFundedAmount) {
		this.alreadyFundedAmount = alreadyFundedAmount;
	}

	public double getTenor() {
		return tenor;
	}

	public void setTenor(double tenor) {
		this.tenor = tenor;
	}

	public double getReturnAmount() {
		return returnAmount;
	}

	public void setReturnAmount(double returnAmount) {
		this.returnAmount = returnAmount;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public double getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(double loanAmount) {
		this.loanAmount = loanAmount;
	}

	public double getLenderXIRR() {
		return lenderXIRR;
	}

	public void setLenderXIRR(double lenderXIRR) {
		this.lenderXIRR = lenderXIRR;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getContract() {
		return contract;
	}

	public void setContract(String contract) {
		this.contract = contract;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public boolean isAlreadyFunded() {
		return alreadyFunded;
	}

	public void setAlreadyFunded(boolean alreadyFunded) {
		this.alreadyFunded = alreadyFunded;
	}

	public double getAlreadyCommitedAmount() {
		return alreadyCommitedAmount;
	}

	public void setAlreadyCommitedAmount(double alreadyCommitedAmount) {
		this.alreadyCommitedAmount = alreadyCommitedAmount;
	}

}
