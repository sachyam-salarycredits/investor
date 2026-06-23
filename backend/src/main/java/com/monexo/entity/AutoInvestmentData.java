package com.monexo.entity;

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
@Setter
@Getter
@ToString
@Table(name = "auto_investment_data")
public class AutoInvestmentData {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private Integer id;

	@Column(name = "category_type")
	private String categoryType;
	
	@Column(name = "conservative_risk")
	private String conservativeRisk;
	
	@Column(name = "moderate_risk")
	private String moderateRisk;
	
	@Column(name = "high_risk")
	private String highRisk;
	
	@Column(name = "recommended")
	private Boolean recommended;
	
	@Column(name = "auto_investment_enable")
	private Boolean autoInvestmentEnable;
	
	@Column(name = "amount")
	private Integer amount;
	

}
