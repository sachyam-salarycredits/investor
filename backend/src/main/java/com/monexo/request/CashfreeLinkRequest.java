package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeLinkRequest {

	private String partnerCustId;
	
	private CashFreeOrderRequest cashFreeOrderRequest;
}
