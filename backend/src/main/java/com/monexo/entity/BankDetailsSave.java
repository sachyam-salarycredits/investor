package com.monexo.entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;

import com.google.gson.Gson;

@Entity
@Table(name = "bank_details_save")
public class BankDetailsSave {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private int id;

	@NotEmpty(message = "customer_id should not be null or empty")
	@Column(name = "customer_id", unique = true, nullable = false)
	private String customerId;

	@NotEmpty(message = "ACCOUNT_HOLDER_NAME should not be null or empty")
	@Column(name = "ACCOUNT_HOLDER_NAME")
	private String acountHolderName;

	@NotEmpty(message = "ACCOUNT_NUMBER should not be null or empty")
	@Column(name = "ACCOUNT_NUMBER")
	private String accountNumber;

	@NotEmpty(message = "BANK_NAME should not be null or empty")
	@Column(name = "BANK_NAME")
	private String bankName;

	@NotEmpty(message = "IFSC_CODE should not be null or empty")
	@Column(name = "IFSC_CODE")
	private String ifscCode;

	@NotEmpty(message = "BRANCH_NAME should not be null or empty")
	@Column(name = "BRANCH_NAME")
	private String branchName;
	
	//@NotEmpty(message = "micr_code should not be null or empty")
	@Column(name = "micr_code")
	private String micrCode;
	
	//@NotEmpty(message = "account_type should not be null or empty")
	@Column(name = "account_type")
	private String accountType;
	
	
	
	//@NotEmpty(message = "address should not be null or empty")
	private String address;
	
	private String upiId;

	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "sf_status_res_to_tbl_id", referencedColumnName = "id")
	private SalesForceStatusRespectToTable salesForceStatusRespectToTable;
	

	public String getMicrCode() {
		return micrCode;
	}

	public void setMicrCode(String micrCode) {
		this.micrCode = micrCode;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getAcountHolderName() {
		return acountHolderName;
	}

	public void setAcountHolderName(String acountHolderName) {
		this.acountHolderName = acountHolderName;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getIfscCode() {
		return ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String upiId) {
		this.upiId = upiId;
	}

	public SalesForceStatusRespectToTable getSalesForceStatusRespectToTable() {
		return salesForceStatusRespectToTable;
	}

	public void setSalesForceStatusRespectToTable(SalesForceStatusRespectToTable salesForceStatusRespectToTable) {
		this.salesForceStatusRespectToTable = salesForceStatusRespectToTable;
	}

	@Override
	public String toString() {
		return "BankDetailsSave JSON : "+new Gson().toJson(this);
	}




}
