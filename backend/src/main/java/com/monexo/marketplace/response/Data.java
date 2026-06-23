package com.monexo.marketplace.response;

import java.util.Date;

public class Data {

	public TotalNetYeild totalNetYeild;
	public TotalIncome totalIncome;
	public TotalFundsWithdrawn totalFundsWithdrawn;
	public TotalFundsTransferred totalFundsTransferred;
	public TotalAvailableBalance totalAvailableBalance;
	public Integer LoansFullyCompleted;
	public Integer liveLoans;
	public Date ffd;
	public Boolean marketMaker;

	public TotalNetYeild getTotalNetYeild() {
		return totalNetYeild;
	}

	public void setTotalNetYeild(TotalNetYeild totalNetYeild) {
		this.totalNetYeild = totalNetYeild;
	}

	public TotalIncome getTotalIncome() {
		return totalIncome;
	}

	public void setTotalIncome(TotalIncome totalIncome) {
		this.totalIncome = totalIncome;
	}

	public TotalFundsWithdrawn getTotalFundsWithdrawn() {
		return totalFundsWithdrawn;
	}

	public void setTotalFundsWithdrawn(TotalFundsWithdrawn totalFundsWithdrawn) {
		this.totalFundsWithdrawn = totalFundsWithdrawn;
	}

	public TotalFundsTransferred getTotalFundsTransferred() {
		return totalFundsTransferred;
	}

	public void setTotalFundsTransferred(TotalFundsTransferred totalFundsTransferred) {
		this.totalFundsTransferred = totalFundsTransferred;
	}

	public TotalAvailableBalance getTotalAvailableBalance() {
		return totalAvailableBalance;
	}

	public void setTotalAvailableBalance(TotalAvailableBalance totalAvailableBalance) {
		this.totalAvailableBalance = totalAvailableBalance;
	}
	public Integer getLoansFullyCompleted() {
		return LoansFullyCompleted;
	}

	public void setLoansFullyCompleted(Integer loansFullyCompleted) {
		LoansFullyCompleted = loansFullyCompleted;
	}

	public Integer getLiveLoans() {
		return liveLoans;
	}

	public void setLiveLoans(Integer liveLoans) {
		this.liveLoans = liveLoans;
	}
	public Date getFfd() {
		return ffd;
	}

	public void setFfd(Date ffd) {
		this.ffd = ffd;
	}

	public Boolean getMarketMaker() {
		return marketMaker;
	}

	public void setMarketMaker(Boolean marketMaker) {
		this.marketMaker = marketMaker;
	}
	
	@Override
	public String toString() {
		return "Data [totalNetYeild=" + totalNetYeild + ", totalIncome=" + totalIncome + ", totalFundsWithdrawn="
				+ totalFundsWithdrawn + ", totalFundsTransferred=" + totalFundsTransferred + ", totalAvailableBalance="
				+ totalAvailableBalance + ", LoansFullyCompleted=" + LoansFullyCompleted + ", liveLoans=" + liveLoans
				+ ", ffd=" + ffd + ", marketMaker=" + marketMaker + "]";
	}

}
