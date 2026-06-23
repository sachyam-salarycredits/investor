package com.monexo.entity;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "upi_config_status")
@Setter
@Getter
@ToString
public class UpiConfigStatus {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "record_Id")
	private Long recordId;
	
	@Column(name = "status")
	private Boolean status = false;
	
	@Column(name = "max_amount", length = 45)
	private String maxAmount;

}