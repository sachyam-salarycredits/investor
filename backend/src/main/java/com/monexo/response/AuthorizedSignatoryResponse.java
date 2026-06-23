package com.monexo.response;

import java.util.Date;

public class AuthorizedSignatoryResponse {

	private String authorizedSignatoryName;
	private long date;
	private String aadharNumber;
	private String fileUrl;

	public AuthorizedSignatoryResponse(String authorizedSignatoryName, Date date, String aadharNumber, String fileUrl) {
		super();
		this.authorizedSignatoryName = authorizedSignatoryName;
		this.date = date.getTime();
		this.aadharNumber = aadharNumber;
		this.fileUrl = fileUrl;
	}

	public String getAuthorizedSignatoryName() {
		return authorizedSignatoryName;
	}

	public void setAuthorizedSignatoryName(String authorizedSignatoryName) {
		this.authorizedSignatoryName = authorizedSignatoryName;
	}

	

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public long getDate() {
		return date;
	}

	public void setDate(long date) {
		this.date = date;
	}

	@Override
	public String toString() {
		return "AuthorizedSignatoryResponse [authorizedSignatoryName=" + authorizedSignatoryName + ", date=" + date
				+ ", aadharNumber=" + aadharNumber + ", fileUrl=" + fileUrl + "]";
	}
	
	

	
	

}
