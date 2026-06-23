package com.monexo.entity.sip;

import java.sql.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.google.gson.Gson;
import com.monexo.entity.SalesForceStatusRespectToTable;

@Entity
@Table(name = "`sip`")
public class Sip {
	@Id
	@Column(name = "`customer_record_id`")
	private String customerRecordId;
	
	@Column(name = "`type`")	
	private String type;
	
//	@Column(unique = true)
	@Column(name = "`customer`")
	private String customer;
	
	@Column(name = "`status`")
	private String status;
	
	@Column(name = "`agent`")
	private String agent;
	
	@Column(nullable=true,name = "`presdate_value`")
	private Integer pDate;
	
	private String bank_account;
	
	@Column(name = "`mandate`")
	private String mandate;
	
	
	@Column(name = "`id`")
	private String id;
	
	@Column(name = "`object`")
	private String object;
	
	@Column(name = "`created`")
	private Long created;
	
	@Column(name = "`livemode`")
	private Boolean livemode;
	
	private String client_secret;
	
	private String date_submitted;
	
	@Column(name = "`flow`")
	private String flow;
	
	@Column(name = "start_date")
	private Date startDate;
	@Column(name = "end_date")
	private Date endDate;
	
	private String month_duration;
	
	private String sipType;

	private String sipNum;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "nach_debit_sip_id", referencedColumnName = "id")
	private NachDebitSip nach_debit;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "redirect_sip_id", referencedColumnName = "id")
	private RedirectSip redirect;
	
	
	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "sf_status_res_to_tbl_id", referencedColumnName = "id")
	private SalesForceStatusRespectToTable salesForceStatusRespectToTable;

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

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getCustomer() {
		return customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAgent() {
		return agent;
	}

	public void setAgent(String agent) {
		this.agent = agent;
	}

	public String getBank_account() {
		return bank_account;
	}

	public void setBank_account(String bank_account) {
		this.bank_account = bank_account;
	}

	public String getMandate() {
		return mandate;
	}

	public void setMandate(String mandate) {
		this.mandate = mandate;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getObject() {
		return object;
	}

	public void setObject(String object) {
		this.object = object;
	}

	public Long getCreated() {
		return created;
	}

	public void setCreated(Long created) {
		this.created = created;
	}

	public Boolean getLivemode() {
		return livemode;
	}

	public void setLivemode(Boolean livemode) {
		this.livemode = livemode;
	}

	public String getClient_secret() {
		return client_secret;
	}

	public void setClient_secret(String client_secret) {
		this.client_secret = client_secret;
	}

	public String getDate_submitted() {
		return date_submitted;
	}

	public void setDate_submitted(String date_submitted) {
		this.date_submitted = date_submitted;
	}

	public String getFlow() {
		return flow;
	}

	public void setFlow(String flow) {
		this.flow = flow;
	}

	public NachDebitSip getNach_debit() {
		return nach_debit;
	}

	public void setNach_debit(NachDebitSip nach_debit) {
		this.nach_debit = nach_debit;
	}

	public RedirectSip getRedirect() {
		return redirect;
	}

	public void setRedirect(RedirectSip redirect) {
		this.redirect = redirect;
	}

	public String getMonth_duration() {
		return month_duration;
	}

	public void setMonth_duration(String month_duration) {
		this.month_duration = month_duration;
	}

	public SalesForceStatusRespectToTable getSalesForceStatusRespectToTable() {
		return salesForceStatusRespectToTable;
	}

	public void setSalesForceStatusRespectToTable(SalesForceStatusRespectToTable salesForceStatusRespectToTable) {
		this.salesForceStatusRespectToTable = salesForceStatusRespectToTable;
	}


	public Integer getpDate() {
		return pDate;
	}

	public void setpDate(Integer pDate) {
		this.pDate = pDate;
	}
	
	public String getSipType() {
		return sipType;
	}
	public void setSipType(String sipType) {
		this.sipType = sipType;
	}
	
	public String getSipNum(){
		return sipNum;
	}
	public void setSipNum(String sipNum) {
		this.sipNum = sipNum;
	}

	@Override
	public String toString() {
		return "Sip JSON: "+new Gson().toJson(this);
	}

	

	
}
