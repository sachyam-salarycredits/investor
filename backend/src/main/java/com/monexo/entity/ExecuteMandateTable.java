package com.monexo.entity;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "Execute_Mandate_Table")
public class ExecuteMandateTable {
	@Id
	private int id;
	private String response;
}
