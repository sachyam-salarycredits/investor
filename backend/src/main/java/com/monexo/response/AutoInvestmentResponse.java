package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AutoInvestmentResponse {

	private double totalAmount;
	private double conservetiveRisk;
	private double moderateRisk;
	private double highRisk;
	private Boolean enable;
	private String flag; 

	public AutoInvestmentResponse(double totalAmount, double conservetiveRisk, double moderateRisk, double highRisk,Boolean enable,String flag) {
		super();
		this.totalAmount = totalAmount;
		this.conservetiveRisk = conservetiveRisk;
		this.moderateRisk = moderateRisk;
		this.highRisk = highRisk;
		this.enable = enable;
		this.flag = flag;
	}

	public AutoInvestmentResponse() {
		super();
	}

	
}
