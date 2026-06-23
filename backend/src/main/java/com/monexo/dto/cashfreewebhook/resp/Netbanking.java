package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Netbanking {
	
	private String channel;
	private String netbanking_bank_code;
	private String netbanking_bank_name;
}