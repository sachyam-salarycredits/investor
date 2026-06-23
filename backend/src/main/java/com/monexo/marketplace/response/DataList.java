package com.monexo.marketplace.response;

public class DataList {
	public LoanDetailsField loanDetailsField;

	public LoanDetailsField getLoanDetailsField() {
		return loanDetailsField;
	}

	public void setLoanDetailsField(LoanDetailsField loanDetailsField) {
		this.loanDetailsField = loanDetailsField;
	}

	@Override
	public String toString() {
		return "DataList [loanDetailsField=" + loanDetailsField + "]";
	}

}
