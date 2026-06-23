package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`response_sip`")
public class ResponseSip {
	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "mndt_accpt_resp_sip_id", referencedColumnName = "id")
	private MndtAccptRespSip MndtAccptResp;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "mndt_rej_resp_sip_id", referencedColumnName = "id")
    private MndtRejRespSip MndtRejResp;
    

   
    

	public MndtRejRespSip getMndtRejResp() {
		return MndtRejResp;
	}

	public void setMndtRejResp(MndtRejRespSip mndtRejResp) {
		MndtRejResp = mndtRejResp;
	}

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public MndtAccptRespSip getMndtAccptResp() {
		return MndtAccptResp;
	}

	public void setMndtAccptResp(MndtAccptRespSip mndtAccptResp) {
		MndtAccptResp = mndtAccptResp;
	}

	@Override
	public String toString() {
		return "ResponseSip [customerRecordId=" + customerRecordId + ", MndtAccptResp=" + MndtAccptResp
				+ ", MndtRejResp=" + MndtRejResp + "]";
	}


	
	
}
