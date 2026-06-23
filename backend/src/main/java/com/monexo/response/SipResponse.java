package com.monexo.response;

//@JsonInclude(value = JsonInclude.Include.NON_NULL)
//@JsonIgnoreProperties(ignoreUnknown = true)
public class SipResponse {
	private int amount_maximum;
	private String debtor_agent_code;
	private String debtor_account_name;
	private String debtor_account_number;
	private String debtor_email;
	private String customerRecordId;
	private String month_duration;
	private String authMode;
	private String presdatevalue;
	private Boolean sipFlag;
	
	
	public SipResponse(int amount_maximum, String debtor_agent_code, String debtor_account_name,
			String debtor_account_number, String debtor_email, String customerRecordId, String month_duration) {
		super();
		this.amount_maximum = amount_maximum;
		this.debtor_agent_code = debtor_agent_code;
		this.debtor_account_name = debtor_account_name;
		this.debtor_account_number = debtor_account_number;
		this.debtor_email = debtor_email;
		this.customerRecordId = customerRecordId;
		this.month_duration = month_duration;
	}
	public int getAmount_maximum() {
		return amount_maximum;
	}
	public void setAmount_maximum(int amount_maximum) {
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
	public String getCustomerRecordId() {
		return customerRecordId;
	}
	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}
	public String getMonth_duration() {
		return month_duration;
	}
	public void setMonth_duration(String month_duration) {
		this.month_duration = month_duration;
	}
	public Boolean getSipFlag() {
		return sipFlag;
	}
	public void setSipFlag(Boolean sipFlag) {
		this.sipFlag = sipFlag;
	}
	public String getAuthMode() {
		return authMode;
	}
	public void setAuthMode(String authMode) {
		this.authMode = authMode;
	}
	public String getPresdatevalue() {
		return presdatevalue;
	}
	public void setPresdatevalue(String presdatevalue) {
		this.presdatevalue = presdatevalue;
	}
	

}
