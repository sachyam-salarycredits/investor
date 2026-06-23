package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@Table(name = "flyy_refer_by_data")
@ToString
public class FlyyReferByData {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column (name ="`id`" ,nullable = false)
	private Integer id;
	
	@Column(name = "user_name")
	private String userName;
	
	@Column(name = "flyy_url")
	private String flyyUrl;
	
	@Column(name = "refer_code")
	private String referCode;
	
	@Column(name = "customer_id")
	private String customerId;

}
