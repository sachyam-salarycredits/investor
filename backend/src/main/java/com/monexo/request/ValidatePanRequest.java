package com.monexo.request;

import javax.validation.constraints.NotEmpty;

public class ValidatePanRequest {

	@NotEmpty(message = "PAN should not be null or empty")
	private String pan;

	@NotEmpty(message = "dob should not be null or empty")
	private String dob;

	public String getPan() {
		return this.pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getDob() {
		return this.dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	@Override
	public String toString() {
		return "ValidatePanRequest [pan=" + pan + ", dob=" + dob + "]";
	}

}
