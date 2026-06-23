package com.monexo.dto;

import java.time.LocalDate;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString
public class MultipleSIPMailDTO {

	private Double amount;
	private Integer presDate;
	private String sipType;
	private LocalDate startDate;
	private LocalDate endDate;
	private String status;
	private String fullName;
	private String customerId;
	private String email;

	public MultipleSIPMailDTO(Double amount, Integer presDate, String sipType, LocalDate startDate, LocalDate endDate,
			String status, String fullName, String customerId, String email) {
		super();
		this.amount = amount;
		this.presDate = presDate;
		this.sipType = sipType;
		this.startDate = startDate;
		this.endDate = endDate;
		this.status = status;
		this.fullName = fullName;
		this.customerId = customerId;
		this.email = email;
	}
}