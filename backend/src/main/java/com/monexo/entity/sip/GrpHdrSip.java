package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`grp_hdr_sip`")
public class GrpHdrSip {
	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	private String MsgId;
	private String CreDtTm;
	private String ReqInitPty;

	




	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public String getMsgId() {
		return MsgId;
	}

	public void setMsgId(String msgId) {
		MsgId = msgId;
	}

	public String getCreDtTm() {
		return CreDtTm;
	}

	public void setCreDtTm(String creDtTm) {
		CreDtTm = creDtTm;
	}

	public String getReqInitPty() {
		return ReqInitPty;
	}

	public void setReqInitPty(String reqInitPty) {
		ReqInitPty = reqInitPty;
	}

	@Override
	public String toString() {
		return "GrpHdrSip [customerRecordId=" + customerRecordId + ", MsgId=" + MsgId + ", CreDtTm=" + CreDtTm
				+ ", ReqInitPty=" + ReqInitPty + "]";
	}
	

}
