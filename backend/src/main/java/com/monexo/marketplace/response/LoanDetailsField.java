package com.monexo.marketplace.response;

public class LoanDetailsField {

	public FinancialDetails financialDetails;
	public Object activeLoans;
	public AboutBorrower aboutBorrower;

	public FinancialDetails getFinancialDetails() {
		return financialDetails;
	}

	public void setFinancialDetails(FinancialDetails financialDetails) {
		this.financialDetails = financialDetails;
	}

	public Object getActiveLoans() {
		return activeLoans;
	}

	public void setActiveLoans(Object activeLoans) {
		this.activeLoans = activeLoans;
	}

	public AboutBorrower getAboutBorrower() {
		return aboutBorrower;
	}

	public void setAboutBorrower(AboutBorrower aboutBorrower) {
		this.aboutBorrower = aboutBorrower;
	}

	@Override
	public String toString() {
		return "LoanDetailsField [financialDetails=" + financialDetails + ", activeLoans=" + activeLoans
				+ ", aboutBorrower=" + aboutBorrower + "]";
	}

	
}
