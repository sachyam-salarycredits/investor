package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeAuthorizeResponse {

	private String status;
	private int subCode;
	private String message;
	private CashfreeAuthorizeDTO data;

}
