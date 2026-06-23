package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PaymentMethod {
	private Upi upi;
	private Netbanking netbanking;
}
