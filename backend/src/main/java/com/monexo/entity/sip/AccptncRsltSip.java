package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`accptnc_rslt_sip`")
public class AccptncRsltSip {

	@Id
	@Column(name = "`id`")
	private String customerRecordId;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "dbtr_sip_id", referencedColumnName = "id")
	private DbtrSip DBTR;
    
	private String AccptRefNo;
	private String Accptd;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "rjct_rsn_sip_id", referencedColumnName = "id")
	private RjctRsnSip RjctRsn;





	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public DbtrSip getDBTR() {
		return DBTR;
	}

	public void setDBTR(DbtrSip dBTR) {
		DBTR = dBTR;
	}

	public String getAccptRefNo() {
		return AccptRefNo;
	}

	public void setAccptRefNo(String accptRefNo) {
		AccptRefNo = accptRefNo;
	}

	public String getAccptd() {
		return Accptd;
	}

	public void setAccptd(String accptd) {
		Accptd = accptd;
	}

	public RjctRsnSip getRjctRsn() {
		return RjctRsn;
	}

	public void setRjctRsn(RjctRsnSip rjctRsn) {
		RjctRsn = rjctRsn;
	}

	@Override
	public String toString() {
		return "AccptncRsltSip [customerRecordId=" + customerRecordId + ", DBTR=" + DBTR + ", AccptRefNo=" + AccptRefNo
				+ ", Accptd=" + Accptd + ", RjctRsn=" + RjctRsn + "]";
	}
    
	
	
}
