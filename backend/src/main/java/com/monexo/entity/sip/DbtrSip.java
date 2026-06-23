package com.monexo.entity.sip;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "`dbtr_sip`")
public class DbtrSip {
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	private String IFSC;
	
	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public String getIFSC() {
		return IFSC;
	}

	public void setIFSC(String iFSC) {
		IFSC = iFSC;
	}

	@Override
	public String toString() {
		return "DbtrSip [customerRecordId=" + customerRecordId + ", IFSC=" + IFSC + "]";
	}

	

	
	
}
