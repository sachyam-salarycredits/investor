package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class PartnerClientRequest {
	
	private String pageNo;
	private String customerId;
	private String filterBy;
	private String category;
	
}
