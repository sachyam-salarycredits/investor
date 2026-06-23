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

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Entity
@Getter
@Setter
@Table(name = "apilogs")
@ToString
public class ApiLogs {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column (name ="`id`" ,nullable = false)
	private Integer id;
	
	@Column(name = "customer_id",nullable = false)
	private String customerId;
	
	@Column(name = "api_type")
	private String apiType;
	
	@Column(name = "result")
	private boolean result;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@Column(name = "cause")
	private String cause;

}
