package com.monexo.entity;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "Balance_Table")
@Getter
@Setter
@ToString
public class BalanceTable {
	@Id
	private String customer_id;
	private Date firstFundDate;
	private double totalFundsTransferred;
	private double availableBalance;
	private int liveLoans;
	private Boolean marketMaker;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	private Date updated_date;
	

}
