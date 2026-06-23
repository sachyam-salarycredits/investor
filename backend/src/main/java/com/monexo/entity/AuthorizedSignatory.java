package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.google.gson.Gson;

@Entity
@Table(name = "authorized_signatory")

public class AuthorizedSignatory {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@Column(name = "customer_id",nullable = false,unique = true)
	private String customerId;

	@Column(name = "authorized_signatory_name")
	private String authorizedSignatoryName;

	@Column(name = "date")
	private Date date;
	
	@Transient /* date and Asdate same parameter for salesforce (Asdate)*/
	private Date Asdate;

	@Column(name = "aadharNumber")
	private String aadharNumber;

	@Column(name = "fileUrl")
	private String fileUrl;
	
	
	

	public Date getAsdate() {
		return date;
	}

	public void setAsdate(Date asdate) {
		Asdate = asdate;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getAuthorizedSignatoryName() {
		return authorizedSignatoryName;
	}

	public void setAuthorizedSignatoryName(String authorizedSignatoryName) {
		this.authorizedSignatoryName = authorizedSignatoryName;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date Date) {
		this.date = Date;
	}

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "AuthorizedSignatory JSON : "+new Gson().toJson(this);
	}

}
