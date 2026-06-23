package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CustomerDetails {
	private String customer_name;
	private String customer_id;
	private String customer_email;
	private String customer_phone;
}