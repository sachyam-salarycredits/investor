package com.monexo.entity;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class MultipleSip {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	private String customerId;
	
	private LocalDate startDate;
	
	private LocalDate endDate;
	
	private Integer tenure;
	
	private String status;
	
	private String sipType;
	
	@Column(name = "sip_amount", columnDefinition = "DOUBLE")
	private Double sipAmount;
	
	private String authMode;
	
	private Integer presDate;
	
	private String sipId;
	
	private String customer;
	
	private String bank_account;
	
	private String mandate;
	
	private String client_secret;
	
	private String MndtId;
	
	private String MndtReqId;
	
	private String NPCI_RefMsgId;
	
	private String sipNum;
	
	public MultipleSip() {
		super();
	}
	public MultipleSip(String customerId, String startDate, String endDate, String tenure, String status,
			String sipType, int sipAmount, int presDate, String sipId, String customer,
			String bank_account, String mandate, String client_secret, String mndtId, String mndtReqId,
			String nPCI_RefMsgId, String sipNum) {
		super();
		this.customerId = customerId;
		this.startDate = LocalDate.parse(startDate);
		this.endDate = LocalDate.parse(endDate);
		this.tenure = Integer.valueOf(tenure);
		this.status = status;
		this.sipType = sipType;
		this.sipAmount = Double.valueOf(sipAmount);
		this.presDate = presDate;
		this.sipId = sipId;
		this.customer = customer;
		this.bank_account = bank_account;
		this.mandate = mandate;
		this.client_secret = client_secret;
		MndtId = mndtId;
		MndtReqId = mndtReqId;
		NPCI_RefMsgId = nPCI_RefMsgId;
		this.sipNum = sipNum;
	}
	
}
