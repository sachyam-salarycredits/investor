package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.sun.istack.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Setter
@Getter
@ToString
@Entity
@Table(name ="portfolio_status")
public class PortfolioStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private int id;
	
	@NotNull
	@Column(name = "tab_id")
	private String tabId;
	
	@NotNull
	@Column(name = "tab_name")
	private String name;
	
	@Column(name = "tab_status")
	private Boolean  status;
	
}
