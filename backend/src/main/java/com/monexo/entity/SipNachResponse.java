package com.monexo.entity;

import java.sql.Timestamp;
import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class SipNachResponse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private String transactionDate;	
	private String customerId;	
	private String umrnNumber;
	private String acNumber;
	private String sipAmount;
	private String trnxRefNum;
	private String status;
	
	@CreationTimestamp
	@Temporal(TemporalType.DATE) //  TemporalType.TIMESTAMP)
	private Date createDate;

	
}