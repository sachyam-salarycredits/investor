package com.monexo.marketplace.response;

import java.util.ArrayList;

public class TotalAvailableBalance {

	public ArrayList<Object> statement;
    public double availableBalance;

	public ArrayList<Object> getStatement() {
		return statement;
	}

	public void setStatement(ArrayList<Object> statement) {
		this.statement = statement;
	}

	public double getAvailableBalance() {
		return availableBalance;
	}

	public void setAvailableBalance(double availableBalance) {
		this.availableBalance = availableBalance;
	}

	@Override
	public String toString() {
		return "TotalAvailableBalance [statement=" + statement + ", availableBalance=" + availableBalance + "]";
	}

}
