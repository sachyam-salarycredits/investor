package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class UserTypeUpdateRequest {
	
	private String customerId;
	
	private boolean partner;
	
	private boolean employee;
	
	private boolean investor;

}
