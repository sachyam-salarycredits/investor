package com.monexo.request;

import javax.validation.constraints.NotEmpty;

public class GetBankDetailsRequest {
	
	@NotEmpty(message = "ifsc code should not be null or empty")
	private String ifscCode;

	public String getIfscCode() {
		return this.ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	@Override
	public String toString() {
		return "GetBankDetailsRequest [ifscCode=" + ifscCode + "]";
	}
	
	
}
