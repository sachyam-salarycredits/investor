package com.monexo.request;

public class KarzaRequest {
	private String pan;
	private String dob;
	private String consent;
	private String getContactDetails;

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

	public String getConsent() {
		return this.consent;
	}

	public void setConsent(String consent) {
		this.consent = consent;
	}

	public String getGetContactDetails() {
		return this.getContactDetails;
	}

	public void setGetContactDetails(String getContactDetails) {
		this.getContactDetails = getContactDetails;
	}

}
