package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`undrlyg_accptnc_dtls_sip`")
public class UndrlygAccptncDtlsSip {

	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "accptnc_rslt_sip_id", referencedColumnName = "id")
	private AccptncRsltSip AccptncRslt;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "orgnl_msg_inf_sip_id", referencedColumnName = "id")
	private OrgnlMsgInfSip OrgnlMsgInf;

    

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public AccptncRsltSip getAccptncRslt() {
		return AccptncRslt;
	}

	public void setAccptncRslt(AccptncRsltSip accptncRslt) {
		AccptncRslt = accptncRslt;
	}

	public OrgnlMsgInfSip getOrgnlMsgInf() {
		return OrgnlMsgInf;
	}

	public void setOrgnlMsgInf(OrgnlMsgInfSip orgnlMsgInf) {
		OrgnlMsgInf = orgnlMsgInf;
	}

	@Override
	public String toString() {
		return "UndrlygAccptncDtlsSip [customerRecordId=" + customerRecordId + ", AccptncRslt=" + AccptncRslt
				+ ", OrgnlMsgInf=" + OrgnlMsgInf + "]";
	}

    
	
}
