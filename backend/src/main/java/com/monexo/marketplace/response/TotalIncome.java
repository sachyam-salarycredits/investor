package com.monexo.marketplace.response;

import java.util.ArrayList;

import com.google.gson.Gson;

public class TotalIncome {
	 public ArrayList<Object> statement;
	    public String income;
	    
	    
	public ArrayList<Object> getStatement() {
		return statement;
	}
	public void setStatement(ArrayList<Object> statement) {
		this.statement = statement;
	}
	public String getIncome() {
		return income;
	}
	public void setIncome(String income) {
		this.income = income;
	}
	@Override
	public String toString() {
		return "TotalIncome JSON : "+new Gson().toJson(this);
	}

}
