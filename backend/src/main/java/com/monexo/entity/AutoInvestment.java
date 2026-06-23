package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.google.gson.Gson;

@Entity
@Table(name = "AutoInvestment")
public class AutoInvestment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private Integer id;

	@Column(name = "customer_id", nullable = false, unique = true)
	private String customerId;

	@Column(name = "totalamount")
	private double totalAmount;

	@Column(name = "conservetiverisk")
	private double conservetiveRisk;


	@Column(name ="moderaterisk")
	private double moderateRisk;


	@Column(name ="highrisk")
	private double highRisk;
	
	@Column(name = "`enable`")
	private Boolean enable ;


	public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public String getCustomerId() {
		return customerId;
	}


	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}


	public double getTotalAmount() {
		return totalAmount;
	}


	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}


	public double getConservetiveRisk() {
		return conservetiveRisk;
	}


	public void setConservetiveRisk(double conservetiveRisk) {
		this.conservetiveRisk = conservetiveRisk;
	}


	public double getModerateRisk() {
		return moderateRisk;
	}


	public void setModerateRisk(double moderateRisk) {
		this.moderateRisk = moderateRisk;
	}


	public double getHighRisk() {
		return highRisk;
	}


	public void setHighRisk(double highRisk) {
		this.highRisk = highRisk;
	}


	public Boolean getEnable() {
		return enable;
	}


	public void setEnable(Boolean enable) {
		this.enable = enable;
	}


	@Override
	public String toString() {
		return "AutoInvestment JSON : "+new Gson().toJson(this);
	}

	



	
}