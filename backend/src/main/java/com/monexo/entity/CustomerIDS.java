package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name ="Customer_ids")
public class CustomerIDS {
	
	@Id
	@Column(name ="phonenumber")
	private String phonenumber;
	
	@Column(name = "customerId")
	private String customerId;

	public String getPhonenumber() {
		return phonenumber;
	}

	public void setPhonenumber(String phonenumber) {
		this.phonenumber = phonenumber;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId (String customerId) {
		this.customerId = customerId;
	}
	
	

}
