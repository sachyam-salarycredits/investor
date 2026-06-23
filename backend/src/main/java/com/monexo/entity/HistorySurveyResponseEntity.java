package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@Table(name = "history_survey_response_data")
@ToString
public class HistorySurveyResponseEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column (name ="id" ,nullable = false)
	private Integer id;
	
	@Column(name = "customer_id",nullable = false)
	private String customer_id;
	
	@Column(name = "question")
	private String question;
	
	@Column(name = "response")
	private String response;
	
	@CreationTimestamp
	@Temporal(TemporalType.DATE)
	@Column(name = "created_time")
	private Date created_time;
	
	@Column( name ="end_date")
	private String endDate;
	
	@Column( name ="start_date")
	private String startDate;
	
	@Column( name = "userType")
	private String userType;
	
	@Column( name = "surveyId")
	private String surveyId;
	
}

