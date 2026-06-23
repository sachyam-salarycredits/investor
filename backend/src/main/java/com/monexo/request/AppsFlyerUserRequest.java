package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class AppsFlyerUserRequest {
	
	private String customerId;
	private String os;
	private String event;
	private String revenue;
	private String currency;
	
	
	
}
