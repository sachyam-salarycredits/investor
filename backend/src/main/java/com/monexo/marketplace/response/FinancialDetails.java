package com.monexo.marketplace.response;

public class FinancialDetails {

	public Object vintageInBureauMonths;
	public Object monexoRating;
	public Object mobileAppDownload;
	public String digitalBankVerification;
	public Object debtServiceRatio;
	public Object currentNetSalary;
	public Object bureauScore;

	public Object getVintageInBureauMonths() {
		return vintageInBureauMonths;
	}

	public void setVintageInBureauMonths(Object vintageInBureauMonths) {
		this.vintageInBureauMonths = vintageInBureauMonths;
	}

	public Object getMonexoRating() {
		return monexoRating;
	}

	public void setMonexoRating(Object monexoRating) {
		this.monexoRating = monexoRating;
	}

	public Object getMobileAppDownload() {
		return mobileAppDownload;
	}

	public void setMobileAppDownload(Object mobileAppDownload) {
		this.mobileAppDownload = mobileAppDownload;
	}

	public String getDigitalBankVerification() {
		return digitalBankVerification;
	}

	public void setDigitalBankVerification(String digitalBankVerification) {
		this.digitalBankVerification = digitalBankVerification;
	}

	public Object getDebtServiceRatio() {
		return debtServiceRatio;
	}

	public void setDebtServiceRatio(Object debtServiceRatio) {
		this.debtServiceRatio = debtServiceRatio;
	}

	public Object getCurrentNetSalary() {
		return currentNetSalary;
	}

	public void setCurrentNetSalary(Object currentNetSalary) {
		this.currentNetSalary = currentNetSalary;
	}

	public Object getBureauScore() {
		return bureauScore;
	}

	public void setBureauScore(Object bureauScore) {
		this.bureauScore = bureauScore;
	}

	@Override
	public String toString() {
		return "FinancialDetails [vintageInBureauMonths=" + vintageInBureauMonths + ", monexoRating=" + monexoRating
				+ ", mobileAppDownload=" + mobileAppDownload + ", digitalBankVerification=" + digitalBankVerification
				+ ", debtServiceRatio=" + debtServiceRatio + ", currentNetSalary=" + currentNetSalary + ", bureauScore="
				+ bureauScore + "]";
	}

	
}
