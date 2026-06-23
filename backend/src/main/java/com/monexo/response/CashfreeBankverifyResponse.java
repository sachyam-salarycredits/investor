package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeBankverifyResponse {

	private String status;
	private int subCode;
	private String message;
	private String accountStatus;
	private String accountStatusCode;
	private CashfreeBankVerifyDTO data;

}
