package com.monexo.marketplace.response;

import com.google.gson.Gson;

public class Statement {

	public String t_Date;
	public double amount;

	public String getT_Date() {
		return t_Date;
	}

	public void setT_Date(String t_Date) {
		this.t_Date = t_Date;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	@Override
	public String toString() {
		return "Statement JSON : "+new Gson().toJson(this);
	}
	
	

}
