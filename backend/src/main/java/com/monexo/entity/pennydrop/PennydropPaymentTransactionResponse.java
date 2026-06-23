package com.monexo.entity.pennydrop;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "`penny_drop_payment_transaction`")
public class PennydropPaymentTransactionResponse {

	@Id
	@Column(name = "`id`")
	private String customerRecordId;

    @Transient
	private PennydropResponseMessageHeader msgHdr;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "penny_drop_msg_body_id", referencedColumnName = "id")
	private PennydropResponseMessageBody msgBdy;

	public PennydropResponseMessageHeader getMsgHdr() {
		return msgHdr;
	}

	public void setMsgHdr(PennydropResponseMessageHeader msgHdr) {
		this.msgHdr = msgHdr;
	}

	public PennydropResponseMessageBody getMsgBdy() {
		return msgBdy;
	}

	public void setMsgBdy(PennydropResponseMessageBody msgBdy) {
		this.msgBdy = msgBdy;
	}

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	@Override
	public String toString() {
		return "PennydropPaymentTransactionResponse [customerRecordId=" + customerRecordId + ", msgHdr=" + msgHdr
				+ ", msgBdy=" + msgBdy + "]";
	}
	

}
