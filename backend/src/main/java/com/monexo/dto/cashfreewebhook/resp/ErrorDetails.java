package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ErrorDetails {
	
	private String error_code;
	private String error_description;
	private String error_reason;
	private String error_source;
}

