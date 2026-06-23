package com.monexo.marketplace.response;

import java.util.ArrayList;

public class DataLists {

	 public ArrayList<LoanListData> loanList;

	public ArrayList<LoanListData> getLoanList() {
		return loanList;
	}

	public void setLoanList(ArrayList<LoanListData> loanList) {
		this.loanList = loanList;
	}

	@Override
	public String toString() {
		return "DataLists [loanList=" + loanList + "]";
	}
	 
	 
}
