package com.monexo.marketplace.response;

import java.util.ArrayList;

import com.google.gson.Gson;

public class TotalNetYeild {

	public ArrayList<Object> statement;
    public String netYeild;

	public ArrayList<Object> getStatement() {
		return statement;
	}

	public void setStatement(ArrayList<Object> statement) {
		this.statement = statement;
	}

	public String getNetYeild() {
		if(netYeild == null)
			return "0";
		return netYeild;
	}

	public void setNetYeild(String netYeild) {
		this.netYeild = netYeild;
	}

	@Override
	public String toString() {
		return "TotalNetYeild JSON : "+new Gson().toJson(this);
	}

}
