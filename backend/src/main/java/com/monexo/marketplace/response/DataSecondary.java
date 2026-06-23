package com.monexo.marketplace.response;

import java.util.ArrayList;

public class DataSecondary {

	public ArrayList<SecondaryMarketData> secondaryMarketData;
	public LoanAmountAndSize loanAmountAndSize;

	public ArrayList<SecondaryMarketData> getSecondaryMarketData() {
		return secondaryMarketData;
	}

	public void setSecondaryMarketData(ArrayList<SecondaryMarketData> secondaryMarketData) {
		this.secondaryMarketData = secondaryMarketData;
	}

	public LoanAmountAndSize getLoanAmountAndSize() {
		return loanAmountAndSize;
	}

	public void setLoanAmountAndSize(LoanAmountAndSize loanAmountAndSize) {
		this.loanAmountAndSize = loanAmountAndSize;
	}

	@Override
	public String toString() {
		return "DataSecondary [secondaryMarketData=" + secondaryMarketData + ", loanAmountAndSize=" + loanAmountAndSize
				+ "]";
	}

}
