package com.monexo.marketplace.response;

import java.util.ArrayList;

public class TotalFundsTransferred {

	public String transactionType;
	public Object transactionDate;
	public double transactionAmount;
	public ArrayList<Statement> statement;

	
	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public Object getTransactionDate() {
		return transactionDate;
	}

	public void setTransactionDate(Object transactionDate) {
		this.transactionDate = transactionDate;
	}

	public double getTransactionAmount() {
		return transactionAmount;
	}

	public void setTransactionAmount(double transactionAmount) {
		this.transactionAmount = transactionAmount;
	}

	public ArrayList<Statement> getStatement() {
		return statement;
	}

	public void setStatement(ArrayList<Statement> statement) {
		this.statement = statement;
	}

	@Override
	public String toString() {
		return "TotalFundsTransferred [transactionType=" + transactionType + ", transactionDate=" + transactionDate
				+ ", transactionAmount=" + transactionAmount + ", statement=" + statement + "]";
	}
	

}
