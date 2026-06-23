package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`mndt_error_dtls_sip`")
public class MndtErrorDtlsSip {

	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	private String RejectBy;
	private String ErrorCode;
	private String ErrorDesc;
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
	public String getErrorCode() {
		return ErrorCode;
	}
	public void setErrorCode(String errorCode) {
		ErrorCode = errorCode;
	}
	public String getErrorDesc() {
		return ErrorDesc;
	}
	public void setErrorDesc(String errorDesc) {
		ErrorDesc = errorDesc;
	}
	
	
	
	
}
