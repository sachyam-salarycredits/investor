package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Data {
	private Order order;
	private Payment payment;
	private CustomerDetails customer_details;
	private ErrorDetails error_details;
}
