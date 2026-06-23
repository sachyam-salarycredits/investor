package com.monexo.response;

public class StatementYear {

	private String year;
	private String statementUrl ;
	public String getYear() {
		return year;
	}
	public void setYear(String year) {
		this.year = year;
	}
	public String getStatementUrl() {
		return statementUrl;
	}
	public void setStatementUrl(String statementUrl) {
		this.statementUrl = statementUrl;
	}
	@Override
	public String toString() {
		return "StatementYear [year=" + year + ", statementUrl=" + statementUrl + "]";
	}
	
	
}
