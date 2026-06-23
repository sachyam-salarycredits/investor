package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Payment {
	
	private String cf_payment_id;
	private String payment_status;
	private double payment_amount;
	private String payment_currency;
	private String payment_message;
	private String payment_time;
	private String bank_reference;
	private String auth_id;
	private PaymentMethod payment_method;
	private String payment_group;
	
}