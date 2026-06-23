package com.monexo.marketplace.response;

import java.util.ArrayList;

public class RestSecondaryMarketPlaceDetailsData {
	public ArrayList<Repayment> repayments;
	public AboutInvestmentOrder aboutInvestmentOrder;

	public ArrayList<Repayment> getRepayments() {
		return repayments;
	}

	public void setRepayments(ArrayList<Repayment> repayments) {
		this.repayments = repayments;
	}

	public AboutInvestmentOrder getAboutInvestmentOrder() {
		return aboutInvestmentOrder;
	}

	public void setAboutInvestmentOrder(AboutInvestmentOrder aboutInvestmentOrder) {
		this.aboutInvestmentOrder = aboutInvestmentOrder;
	}

	@Override
	public String toString() {
		return "RestSecondaryMarketPlaceDetailsData [repayments=" + repayments + ", aboutInvestmentOrder="
				+ aboutInvestmentOrder + "]";
	}
	
	

}
