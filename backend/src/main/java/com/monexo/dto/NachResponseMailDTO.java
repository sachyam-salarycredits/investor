package com.monexo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NachResponseMailDTO {
	
	private String sipAmount;
	private String transactionDate;
	private String status;
	private String fullName;
	private String email;
	private String sipType;
	
	public NachResponseMailDTO(String sipAmount, String transactionDate, String status, String fullName, String email,
			String sipType) {
		super();
		this.sipAmount = sipAmount;
		this.transactionDate = transactionDate;
		this.status = status;
		this.fullName = fullName;
		this.email = email;
		this.sipType = sipType;
	}
}
