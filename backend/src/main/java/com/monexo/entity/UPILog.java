package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "upi_log")
public class UPILog {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "status")
	private String status;
	
	@Column(name = "customer_id")
	private String CustomerId;
	
	@Column(name = "vpaman_id")
	private String vpaManId;
	
	@Column(name = "createman_id")
	private String createManId;
	
	@Column(name = "excuteMan_id")
	private String excuteManId;
	
	@Column(name = "max_amount")
	private String maxAmount;
	
	@Column(name = "HMAC", length = 255)
	private String hmac;
	    
	@Column(name = "paymentFlag", length = 45)
	private String paymentFlag;
	
	@Column(name = "pstatus", length = 45)
	private String pstatus;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
}