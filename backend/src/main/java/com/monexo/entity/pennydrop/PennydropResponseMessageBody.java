package com.monexo.entity.pennydrop;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`penny_drop_msg_body`")
public class PennydropResponseMessageBody {
	
	@Id
	@Column(name = "`id`")
	private String customerRecordId;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "penny_drop_payment_id", referencedColumnName = "id")
	private PennyDropPaymentResponse paymentRes;

	
	
	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public PennyDropPaymentResponse getPaymentRes() {
		return paymentRes;
	}

	public void setPaymentRes(PennyDropPaymentResponse paymentRes) {
		this.paymentRes = paymentRes;
	}

	@Override
	public String toString() {
		return "PennydropResponseMessageBody [customerRecordId=" + customerRecordId + ", paymentRes=" + paymentRes
				+ "]";
	}

	
}
