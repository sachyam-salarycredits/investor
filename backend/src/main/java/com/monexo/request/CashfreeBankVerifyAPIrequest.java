package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeBankVerifyAPIrequest {

	private String name;
	private String bankAccount;
	private String ifsc;
	private String phone;
}
