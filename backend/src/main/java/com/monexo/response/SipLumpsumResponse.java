package com.monexo.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SipLumpsumResponse {
	
	private String InterestRate;
	private String[] InvestmentTenure;
	private String[] InvestmentYears;
	private String[] ReturnsTenure;
	private String[] ReturnsYears;
	private String[] Amount;	 
}
