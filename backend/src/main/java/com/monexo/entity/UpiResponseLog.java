package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "Upi_Response_Log")
public class UpiResponseLog {
	@Id
	private int id;
	
	private String customerId;
	private String apiType;
	private boolean result;
	
	@Column(name = "Json_Response", length = 65555)
	private String jsonResponse;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
}
