package com.monexo.entity.pennydrop;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.google.gson.Gson;

@Entity
@Table(name = "`penny_drop`")
public class PennyDropAPIResponse {
	
	@Id
	@Column(name = "`customer_record_id`")
	private String customerRecordId;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "penny_drop_payment_transaction_id", referencedColumnName = "id")
	private PennydropPaymentTransactionResponse paymentTransactionResp;

	
	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public PennydropPaymentTransactionResponse getPaymentTransactionResp() {
		return this.paymentTransactionResp;
	}

	public void setPaymentTransactionResp(PennydropPaymentTransactionResponse paymentTransactionResp) {
		this.paymentTransactionResp = paymentTransactionResp;
	}

	@Override
	public String toString() {
		return "PennyDropAPIResponse JSON : "+new Gson().toJson(this);
	}

}
