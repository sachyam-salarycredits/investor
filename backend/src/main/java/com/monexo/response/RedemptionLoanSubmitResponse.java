package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RedemptionLoanSubmitResponse {

	private String customerId;
	private String ilid;
	private String loanAmount;
	private String xirr;
	private String serviceCharge;
	private String incomeTillDate;
	private String salePriceNow;
	private String earlyRedCost;
}
