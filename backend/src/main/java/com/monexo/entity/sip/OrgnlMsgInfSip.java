package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`orgnl_msg_inf_sip`")
public class OrgnlMsgInfSip {
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	private String MndtId;
	private String CreDtTm;
	private String MndtReqId;
	private String NPCI_RefMsgId;
	
	
	
	public String getCustomerRecordId() {
		return customerRecordId;
	}
	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}
	public String getMndtId() {
		return MndtId;
	}
	public void setMndtId(String mndtId) {
		MndtId = mndtId;
	}
	public String getCreDtTm() {
		return CreDtTm;
	}
	public void setCreDtTm(String creDtTm) {
		CreDtTm = creDtTm;
	}
	public String getMndtReqId() {
		return MndtReqId;
	}
	public void setMndtReqId(String mndtReqId) {
		MndtReqId = mndtReqId;
	}
	public String getNPCI_RefMsgId() {
		return NPCI_RefMsgId;
	}
	public void setNPCI_RefMsgId(String nPCI_RefMsgId) {
		NPCI_RefMsgId = nPCI_RefMsgId;
	}
	@Override
	public String toString() {
		return "OrgnlMsgInfSip [customerRecordId=" + customerRecordId + ", MndtId=" + MndtId + ", CreDtTm=" + CreDtTm
				+ ", MndtReqId=" + MndtReqId + ", NPCI_RefMsgId=" + NPCI_RefMsgId + "]";
	}
	
	
		
}
