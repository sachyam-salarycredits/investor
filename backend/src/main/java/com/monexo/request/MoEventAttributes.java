package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MoEventAttributes {

	private int amount;
	private String no_of_deposits;
	private String paymentMethod;
	private String transaction_date;
	private String first_fund_date;
}
