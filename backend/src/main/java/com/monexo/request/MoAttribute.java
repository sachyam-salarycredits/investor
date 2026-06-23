package com.monexo.request;

import java.sql.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MoAttribute {

	private String name;
	private String first_name;
	private String last_name;
	private String email;
	private int age;
	private String gender;
	private Date create_time;
	private String source;
	private double transactions;
	private double revenue;
}



