package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`rjct_rsn_sip`")
public class RjctRsnSip {
	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	private String RejectBy;
	private String ReasonCode;
	private String ReasonDesc;
	
	
	
	
	public String getCustomerRecordId() {
		return customerRecordId;
	}
	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}
	public String getRejectBy() {
		return RejectBy;
	}
	public void setRejectBy(String rejectBy) {
		RejectBy = rejectBy;
	}
	public String getReasonCode() {
		return ReasonCode;
	}
	public void setReasonCode(String reasonCode) {
		ReasonCode = reasonCode;
	}
	public String getReasonDesc() {
		return ReasonDesc;
	}
	public void setReasonDesc(String reasonDesc) {
		ReasonDesc = reasonDesc;
	}
	@Override
	public String toString() {
		return "RjctRsnSip [customerRecordId=" + customerRecordId + ", RejectBy=" + RejectBy + ", ReasonCode="
				+ ReasonCode + ", ReasonDesc=" + ReasonDesc + "]";
	}
	
}
