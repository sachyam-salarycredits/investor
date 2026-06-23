package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RedemptionResponse {

	private int daysToRedemption;
	private String redemtionDate;
	private Boolean isFunded;
	private Boolean isLoanInvested;
	private String redemptionMsg;
	private Boolean isSfRes;
	
}
