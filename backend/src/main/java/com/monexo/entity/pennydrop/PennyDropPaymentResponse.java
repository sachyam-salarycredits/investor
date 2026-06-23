package com.monexo.entity.pennydrop;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.UpdateTimestamp;

import com.google.gson.Gson;


@Entity
@Table(name = "`penny_drop_payment`")
public class PennyDropPaymentResponse {
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	private String custRef;
	private String coreRef;
	private String instNo;
	private String cmsRef;
	private String status;
	private String statusDesc;
	private String errorCode;
	private String clientCode;
	private String dateTime;
	private String impsStatus;
	private String impsStatusDesc;
	private String impsBeneAccDest;
	private String impsBeneNameDest;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`start_at`")
	private Date stasrtAt;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`end_at`")
	private Date endAt;
	
	@Column(name = "`valid_count`")
	private Integer validCount;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`last_update`")
	private Date lastUpdate;
	
	public String getCustRef() {
		return custRef;
	}

	public void setCustRef(String custRef) {
		this.custRef = custRef;
	}

	public String getCoreRef() {
		return coreRef;
	}

	public void setCoreRef(String coreRef) {
		this.coreRef = coreRef;
	}

	public String getInstNo() {
		return instNo;
	}

	public void setInstNo(String instNo) {
		this.instNo = instNo;
	}

	public String getCmsRef() {
		return cmsRef;
	}

	public void setCmsRef(String cmsRef) {
		this.cmsRef = cmsRef;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStatusDesc() {
		return statusDesc;
	}

	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getClientCode() {
		return clientCode;
	}

	public void setClientCode(String clientCode) {
		this.clientCode = clientCode;
	}

	public String getDateTime() {
		return dateTime;
	}

	public void setDateTime(String dateTime) {
		this.dateTime = dateTime;
	}

	public String getImpsStatus() {
		return impsStatus;
	}

	public void setImpsStatus(String impsStatus) {
		this.impsStatus = impsStatus;
	}

	public String getImpsStatusDesc() {
		return impsStatusDesc;
	}

	public void setImpsStatusDesc(String impsStatusDesc) {
		this.impsStatusDesc = impsStatusDesc;
	}

	public String getImpsBeneAccDest() {
		return impsBeneAccDest;
	}

	public void setImpsBeneAccDest(String impsBeneAccDest) {
		this.impsBeneAccDest = impsBeneAccDest;
	}

	public String getImpsBeneNameDest() {
		return impsBeneNameDest;
	}

	public void setImpsBeneNameDest(String impsBeneNameDest) {
		this.impsBeneNameDest = impsBeneNameDest;
	}

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}
	

	public Date getStasrtAt() {
		return stasrtAt;
	}

	public void setStasrtAt(Date stasrtAt) {
		this.stasrtAt = stasrtAt;
	}

	public Date getEndAt() {
		return endAt;
	}

	public void setEndAt(Date endAt) {
		this.endAt = endAt;
	}

	

	public Integer getValidCount() {
		return validCount;
	}

	public void setValidCount(Integer validCount) {
		this.validCount = validCount;
	}
	
	public Date getLastUpdate() {
		return lastUpdate;
	}

	public void setLastUpdate(Date lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	@Override
	public String toString() {
		return "PennyDropPaymentResponse JSON : "+new Gson().toJson(this);
	}
	

}
