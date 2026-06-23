package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`mndt_rej_resp_sip`")
public class MndtRejRespSip {

	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
	@OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "grp_hdr_sip_id", referencedColumnName = "id")
	private GrpHdrSip GrpHdr;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "orgnl_msg_inf_sip_id", referencedColumnName = "id")
	private OrgnlMsgInfSip OrgnlMsgInf;
   
   
   @OneToOne(cascade = CascadeType.ALL)
   @JoinColumn(name = "mndt_error_dtls_sip_id", referencedColumnName = "id")
   private MndtErrorDtlsSip MndtErrorDtls;


public String getCustomerRecordId() {
	return customerRecordId;
}


public void setCustomerRecordId(String customerRecordId) {
	this.customerRecordId = customerRecordId;
}


public GrpHdrSip getGrpHdr() {
	return GrpHdr;
}


public void setGrpHdr(GrpHdrSip grpHdr) {
	GrpHdr = grpHdr;
}


public OrgnlMsgInfSip getOrgnlMsgInf() {
	return OrgnlMsgInf;
}


public void setOrgnlMsgInf(OrgnlMsgInfSip orgnlMsgInf) {
	OrgnlMsgInf = orgnlMsgInf;
}


public MndtErrorDtlsSip getMndtErrorDtls() {
	return MndtErrorDtls;
}


public void setMndtErrorDtls(MndtErrorDtlsSip mndtErrorDtls) {
	MndtErrorDtls = mndtErrorDtls;
}
   
   
   
   
}
