package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class CashfreeBankResponse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="id")
	private int id;

	@Column(name = "customer_id",unique = true,nullable = false)
	private String customerId;

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	private String status;
	private Integer subCode;
	private String message;
	private String accountStatus;
	private String accountStatusCode;
	private String nameAtBank;
	private String refId;
	private String bankName;
	private String utr;
	private String city;
	private String branch;
	private Integer micr;
	private String nameMatchScore;
	private String nameMatchResult;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`start_at`")
	private Date startsAt;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`end_at`")
	private Date endAt;
	
	@Column(name = "`valid_count`")
	private Integer validCount;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`last_update`")
	private Date lastUpdate;
}
