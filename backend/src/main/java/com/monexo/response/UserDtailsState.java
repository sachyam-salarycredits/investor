package com.monexo.response;

import com.monexo.entity.BankDetailsSave;

public class UserDtailsState {
//	private SignUp signUpdetails;
	private Integer state;
	private BankDetailsSave bankDetails; 
	
	
//	public SignUp getSignUpdetails() {
//		return signUpdetails;
//	}
//	public void setSignUpdetails(SignUp signUpdetails) {
//		this.signUpdetails = signUpdetails;
//	}
	
	
	public BankDetailsSave getBankDetails() {
		return bankDetails;
	}
	public Integer getState() {
		return state;
	}
	public void setState(Integer state) {
		this.state = state;
	}
	public void setBankDetails(BankDetailsSave bankDetails) {
		this.bankDetails = bankDetails;
	}
	
	
	
	

}
