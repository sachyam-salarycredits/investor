package com.monexo.marketplace.response;

public class LoanListData {
	public double totalAmount;
	public Object d_Date;
	public String contractId;

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public Object getD_Date() {
		return d_Date;
	}

	public void setD_Date(Object d_Date) {
		this.d_Date = d_Date;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	@Override
	public String toString() {
		return "LoanListData [totalAmount=" + totalAmount + ", d_Date=" + d_Date + ", contractId=" + contractId + "]";
	}
	
	

}
