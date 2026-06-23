package com.monexo.marketplace.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SecondaryMarketData {
	public double tenorRemaining;
	public double tenorCompleted;
	public String status;
	public String startDate;
	public Object sellingPrice;
	public Object remainingDays;
	public Object rating;
	public String lastPaymentDate;
	public String investorId;
	public double interestRate;
	public String frequency;
	public String endDate;
	@JsonProperty("EMI")
	public double eMI;
	public String contract;
	public double buyersYield;

	public Object getRemainingDays() {
		return remainingDays;
	}

	public void setRemainingDays(Object remainingDays) {
		this.remainingDays = remainingDays;
	}

	public String getInvestorId() {
		return investorId;
	}

	public void setInvestorId(String investorId) {
		this.investorId = investorId;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public double geteMI() {
		return eMI;
	}

	public void seteMI(double eMI) {
		this.eMI = eMI;
	}

	public void setLastPaymentDate(String lastPaymentDate) {
		this.lastPaymentDate = lastPaymentDate;
	}

	public void setInterestRate(double interestRate) {
		this.interestRate = interestRate;
	}

	public void setBuyersYield(double buyersYield) {
		this.buyersYield = buyersYield;
	}

	public double getTenorRemaining() {
		return tenorRemaining;
	}

	public void setTenorRemaining(double tenorRemaining) {
		this.tenorRemaining = tenorRemaining;
	}

	public double getTenorCompleted() {
		return tenorCompleted;
	}

	public void setTenorCompleted(double tenorCompleted) {
		this.tenorCompleted = tenorCompleted;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public Object getSellingPrice() {
		return sellingPrice;
	}

	public void setSellingPrice(Object sellingPrice) {
		this.sellingPrice = sellingPrice;
	}

	public Object getRating() {
		return rating;
	}

	public void setRating(Object rating) {
		this.rating = rating;
	}

	public Object getLastPaymentDate() {
		return lastPaymentDate;
	}

	public Object getInterestRate() {
		return interestRate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public String getContract() {
		return contract;
	}

	public void setContract(String contract) {
		this.contract = contract;
	}

	public Object getBuyersYield() {
		return buyersYield;
	}

	@Override
	public String toString() {
		return "SecondaryMarketData [tenorRemaining=" + tenorRemaining + ", tenorCompleted=" + tenorCompleted
				+ ", status=" + status + ", startDate=" + startDate + ", sellingPrice=" + sellingPrice
				+ ", remainingDays=" + remainingDays + ", rating=" + rating + ", lastPaymentDate=" + lastPaymentDate
				+ ", investorId=" + investorId + ", interestRate=" + interestRate + ", frequency=" + frequency
				+ ", endDate=" + endDate + ", eMI=" + eMI + ", contract=" + contract + ", buyersYield=" + buyersYield
				+ "]";
	}

	
}
