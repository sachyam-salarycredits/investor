package com.monexo.response;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RedemptionLoanSubmitList {
	
	private Double serviceCharge;
	private Double salePrice;
	private Double redeemableAmount;
	private String investedDate;
	private Double investedAmount;
	private String borrowerName;
}
