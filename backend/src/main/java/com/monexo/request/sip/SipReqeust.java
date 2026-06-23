package com.monexo.request.sip;

import java.sql.Date;

import javax.validation.constraints.NotEmpty;

public class SipReqeust {

	private Double amount_maximum;
	
	private String debtor_agent_code;
	
	private String debtor_account_name;
	
	private String debtor_account_number;
	
	private String debtor_email;
	
	@NotEmpty(message = "customerId not be null or empty")
	private String customerId;
	
	private int month_duration;
	
	@NotEmpty(message = "sourceId not be null or empty")
	private String sourceId;
	
	private Date startDate;
	
	private Date endDate;
	
	private String auth_mode;
	
	private int presdatevalue;
	
	private String sipType;
	
	public String getAuth_mode() {
		return auth_mode;
	}
	public void setAuth_mode(String auth_mode) {
		this.auth_mode = auth_mode;
	}
	public String getSourceId() {
		return sourceId;
	}
	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	
	public Double getAmount_maximum() {
		return amount_maximum;
	}
	public void setAmount_maximum(Double amount_maximum) {
		this.amount_maximum = amount_maximum;
	}
	public String getDebtor_agent_code() {
		return debtor_agent_code;
	}
	public void setDebtor_agent_code(String debtor_agent_code) {
		this.debtor_agent_code = debtor_agent_code;
	}
	public String getDebtor_account_name() {
		return debtor_account_name;
	}
	public void setDebtor_account_name(String debtor_account_name) {
		this.debtor_account_name = debtor_account_name;
	}
	public String getDebtor_account_number() {
		return debtor_account_number;
	}
	public void setDebtor_account_number(String debtor_account_number) {
		this.debtor_account_number = debtor_account_number;
	}
	public String getDebtor_email() {
		return debtor_email;
	}
	public void setDebtor_email(String debtor_email) {
		this.debtor_email = debtor_email;
	}
	public Date getStartDate() {
		return startDate;
	}
	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}
	public Date getEndDate() {
		return endDate;
	}
	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}
	public int getMonth_duration() {
		return month_duration;
	}
	public void setMonth_duration(int month_duration) {
		this.month_duration = month_duration;
	}

	public int getPresdatevalue() {
		return presdatevalue;
	}
	public void setPresdatevalue(int presdatevalue) {
		this.presdatevalue = presdatevalue;
	}
	public String getSipType() {
		return sipType;
	}
	public void setSipType(String sipType) {
		this.sipType = sipType;
	}
	
	@Override
	public String toString() {
		return "SipReqeust [amount_maximum=" + amount_maximum + ", debtor_agent_code=" + debtor_agent_code
				+ ", debtor_account_name=" + debtor_account_name + ", debtor_account_number=" + debtor_account_number
				+ ", debtor_email=" + debtor_email + ", customerId=" + customerId + ", month_duration=" + month_duration
				+ ", sourceId=" + sourceId + ", startDate=" + startDate + ", endDate=" + endDate + ", auth_mode="
				+ auth_mode + ", presdatevalue=" + presdatevalue + ", sipType=" + sipType + "]";
	}
	
	
}
