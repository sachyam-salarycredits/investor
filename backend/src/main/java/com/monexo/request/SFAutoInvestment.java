package com.monexo.request;

import java.text.DecimalFormat;

public class SFAutoInvestment {
    private static final DecimalFormat df = new DecimalFormat("0.00");
	private String customerId;

	private String totalAmount;

	private String conservetiveRisk;

	private String moderateRisk;

	private String highRisk;

	public SFAutoInvestment() {
		
	}

	public SFAutoInvestment(String customerId, String totalAmount, String conservetiveRisk, String moderateRisk,
			String highRisk) {
		super();
		this.customerId = customerId;
		this.totalAmount =df.format(Double.valueOf(totalAmount));
		this.conservetiveRisk = df.format(Double.valueOf(conservetiveRisk));
		this.moderateRisk = df.format(Double.valueOf(moderateRisk));
		this.highRisk = df.format(Double.valueOf(highRisk));
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getConservetiveRisk() {
		return conservetiveRisk;
	}

	public void setConservetiveRisk(String conservetiveRisk) {
		this.conservetiveRisk = conservetiveRisk;
	}

	public String getModerateRisk() {
		return moderateRisk;
	}

	public void setModerateRisk(String moderateRisk) {
		this.moderateRisk = moderateRisk;
	}

	public String getHighRisk() {
		return highRisk;
	}

	public void setHighRisk(String highRisk) {
		this.highRisk = highRisk;
	}

	@Override
	public String toString() {
		return "SFAutoInvestment [customerId=" + customerId + ", totalAmount=" + totalAmount + ", conservetiveRisk="
				+ conservetiveRisk + ", moderateRisk=" + moderateRisk + ", highRisk=" + highRisk + "]";
	}
	
}
