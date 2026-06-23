package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DeleteUserAPIRequest {

	private String deleteVia;

	private String panNumber;
	
	private String phoneNumber;
	
	private String customer_cid;
}
