package com.monexo.response;


import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MultipleSipResponse {

	private String customerId;
	
	private String startDate;
	
	private String endDate;
	
	private int tenureLeft;
	
	private int tenure;
	
	private String status;
	
	private String sipType;
	
	private double sipAmount;
	
	private String authMode;
	
	private int presDate;
	
	private boolean sipEnable;
	
	private String sipNum;
	
	private Integer installmentsPaid;
}
