package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.gson.Gson;

@Entity
@Table(name = "ChequeDeposit")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChequeDeposit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="id")
	private int id;

	@Column(name = "customer_id",unique = true,nullable = false)
	private String customerId;

	@Column(name = "chequeNnumber")
	private String chequeNnumber;

	@Transient
	private String ip;

	@Column(name = "enter_amt")
	private int enterAmount;

	private String chequeUrl;

	public String getChequeUrl() {
		return chequeUrl;
	}

	public void setChequeUrl(String chequeUrl) {
		this.chequeUrl = chequeUrl;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getChequeNnumber() {
		return chequeNnumber;
	}

	public void setChequeNnumber(String chequeNnumber) {
		this.chequeNnumber = chequeNnumber;
	}

	

	public int getEnterAmount() {
		return enterAmount;
	}

	public void setEnterAmount(int enterAmount) {
		this.enterAmount = enterAmount;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	
	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}
	

	@Override
	public String toString() {
		return "ChequeDeposit JSON : "+new Gson().toJson(this);
	}

}
