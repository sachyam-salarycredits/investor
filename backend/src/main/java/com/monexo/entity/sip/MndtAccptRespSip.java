package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`mndt_accpt_resp_sip`")
public class MndtAccptRespSip {
	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "grp_hdr_sip_id", referencedColumnName = "id")
	private GrpHdrSip GrpHdr;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "undrlyg_accptnc_dtls_sip_id", referencedColumnName = "id")
	private UndrlygAccptncDtlsSip UndrlygAccptncDtls;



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

	public UndrlygAccptncDtlsSip getUndrlygAccptncDtls() {
		return UndrlygAccptncDtls;
	}

	public void setUndrlygAccptncDtls(UndrlygAccptncDtlsSip undrlygAccptncDtls) {
		UndrlygAccptncDtls = undrlygAccptncDtls;
	}

	@Override
	public String toString() {
		return "MndtAccptRespSip [customerRecordId=" + customerRecordId + ", GrpHdr=" + GrpHdr + ", UndrlygAccptncDtls="
				+ UndrlygAccptncDtls + "]";
	}

	

	
}
