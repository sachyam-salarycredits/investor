package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "status_api_table")
public class StatusTable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="id")
	private int id;

	@Column(name = "customer_id",unique = true,nullable = false)
	private String customerId;
	@Column(name = "fund_transfer")
	private String fundTransfer;
	@Column(name = "authorized_signatory")
	private String authorizedSignatory;
	@Column(name = "adhaar_verification_details")
	private String adhaarVerificationDetails;
	@Column(name = "auto_investment")
	private String autoInvestment;
	private String mip;
	private String sip;
	private String nominee;
	
	@Column(name = "youtube_video")
	private String youtube_video;
	
	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getFundTransfer() {
		return fundTransfer;
	}

	public void setFundTransfer(String fundTransfer) {
		this.fundTransfer = fundTransfer;
	}

	public String getAuthorizedSignatory() {
		return authorizedSignatory;
	}

	public void setAuthorizedSignatory(String authorizedSignatory) {
		this.authorizedSignatory = authorizedSignatory;
	}

	public String getAdhaarVerificationDetails() {
		return adhaarVerificationDetails;
	}

	public void setAdhaarVerificationDetails(String adhaarVerificationDetails) {
		this.adhaarVerificationDetails = adhaarVerificationDetails;
	}

	public String getAutoInvestment() {
		return autoInvestment;
	}

	public void setAutoInvestment(String autoInvestment) {
		this.autoInvestment = autoInvestment;
	}

	public String getMip() {
		return mip;
	}

	public void setMip(String mip) {
		this.mip = mip;
	}

	public String getSip() {
		return sip;
	}

	public void setSip(String sip) {
		this.sip = sip;
	}

	public String getNominee() {
		return nominee;
	}

	public void setNominee(String nominee) {
		this.nominee = nominee;
	}

	public String getYoutube_video() {
		return youtube_video;
	}

	public void setYoutube_video(String youtube_video) {
		this.youtube_video = youtube_video;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

}
