package com.monexo.entity;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class SipLumpsumData {
	@Id
	private String id;
	private String Amount;
	private String ReturnsTenure;
	private String ReturnsYears;
	private String InvestmentTenure;
	private String InvestmentYears;
	private String InterestRate;
}
