package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`nach_debit_Sip`")
public class NachDebitSip {
	@Id
	@Column(name = "`id`")
	private String customerRecordId;

	private int amount_maximum;
	private String date_first_collection;
	private String debtor_agent_code;
	private String debtor_account_name;
	private String debtor_account_number;
	private String debtor_account_type;

	@Column(name = "`frequency`")
	private String frequency;

	private String category_code;
	private String creditor_agent_code;
	private String creditor_utility_code;

	private String date_final_collection;

	private String debtor_agent_mmbid;
	private String debtor_email;
	private String reference1;
	private String reference2;
	@Column(name = "`variant`")
	private String variant;

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public int getAmount_maximum() {
		return amount_maximum;
	}

	public void setAmount_maximum(int amount_maximum) {
		this.amount_maximum = amount_maximum;
	}

	public String getDate_first_collection() {
		return date_first_collection;
	}

	public void setDate_first_collection(String date_first_collection) {
		this.date_first_collection = date_first_collection;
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

	public String getDebtor_account_type() {
		return debtor_account_type;
	}

	public void setDebtor_account_type(String debtor_account_type) {
		this.debtor_account_type = debtor_account_type;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getCategory_code() {
		return category_code;
	}

	public void setCategory_code(String category_code) {
		this.category_code = category_code;
	}

	public String getCreditor_agent_code() {
		return creditor_agent_code;
	}

	public void setCreditor_agent_code(String creditor_agent_code) {
		this.creditor_agent_code = creditor_agent_code;
	}

	public String getCreditor_utility_code() {
		return creditor_utility_code;
	}

	public void setCreditor_utility_code(String creditor_utility_code) {
		this.creditor_utility_code = creditor_utility_code;
	}

	public String getDate_final_collection() {
		return date_final_collection;
	}

	public void setDate_final_collection(String date_final_collection) {
		this.date_final_collection = date_final_collection;
	}

	public String getDebtor_agent_mmbid() {
		return debtor_agent_mmbid;
	}

	public void setDebtor_agent_mmbid(String debtor_agent_mmbid) {
		this.debtor_agent_mmbid = debtor_agent_mmbid;
	}

	public String getDebtor_email() {
		return debtor_email;
	}

	public void setDebtor_email(String debtor_email) {
		this.debtor_email = debtor_email;
	}

	public String getReference1() {
		return reference1;
	}

	public void setReference1(String reference1) {
		this.reference1 = reference1;
	}

	public String getReference2() {
		return reference2;
	}

	public void setReference2(String reference2) {
		this.reference2 = reference2;
	}

	public String getVariant() {
		return variant;
	}

	public void setVariant(String variant) {
		this.variant = variant;
	}

	@Override
	public String toString() {
		return "NachDebitSip [customerRecordId=" + customerRecordId + ", amount_maximum=" + amount_maximum
				+ ", date_first_collection=" + date_first_collection + ", debtor_agent_code=" + debtor_agent_code
				+ ", debtor_account_name=" + debtor_account_name + ", debtor_account_number=" + debtor_account_number
				+ ", debtor_account_type=" + debtor_account_type + ", frequency=" + frequency + ", category_code="
				+ category_code + ", creditor_agent_code=" + creditor_agent_code + ", creditor_utility_code="
				+ creditor_utility_code + ", date_final_collection=" + date_final_collection + ", debtor_agent_mmbid="
				+ debtor_agent_mmbid + ", debtor_email=" + debtor_email + ", reference1=" + reference1 + ", reference2="
				+ reference2 + ", variant=" + variant + "]";
	}
	

}
