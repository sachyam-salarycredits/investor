package com.monexo.marketplace.response;

import java.util.ArrayList;

public class DataPrimary {
	public ArrayList<String> productNames;
	public ArrayList<LoanList> loanList;
	public LoanAmountAndSize loanAmountAndSize;

	public ArrayList<String> getProductNames() {
		return productNames;
	}

	public void setProductNames(ArrayList<String> productNames) {
		this.productNames = productNames;
	}

	public ArrayList<LoanList> getLoanList() {
		return loanList;
	}

	public void setLoanList(ArrayList<LoanList> loanList) {
		this.loanList = loanList;
	}

	public LoanAmountAndSize getLoanAmountAndSize() {
		return loanAmountAndSize;
	}

	public void setLoanAmountAndSize(LoanAmountAndSize loanAmountAndSize) {
		this.loanAmountAndSize = loanAmountAndSize;
	}

}
