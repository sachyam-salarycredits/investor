package com.monexo.entity;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
public class RedemptionConditionTable {

	@Id
	private int id;
	private double minAmount;
	private double maxAmount;
	private int redeemDays;
	
}
