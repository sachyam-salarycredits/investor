package com.monexo.entity;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class MsipAmountTable {
	@Id
	private int id;
	private int amount;
	private String month;
}