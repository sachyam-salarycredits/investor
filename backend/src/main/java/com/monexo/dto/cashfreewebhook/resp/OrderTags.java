package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class OrderTags {

	private String customer_bank_account_number;
	private String customer_bank_code;
	private String customer_bank_ifsc;
}