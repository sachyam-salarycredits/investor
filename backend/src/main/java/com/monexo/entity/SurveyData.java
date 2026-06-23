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
@Getter
@Setter
@Table(name = "survey_data")
@ToString
public class SurveyData {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column (name ="`id`" ,nullable = false)
	private Integer id;
	
	@Column(name = "question")
	private String question;
	
	@Column(name = "option_1")
	private String option_1;
	
	@Column(name = "option_2")
	private String option_2;
	
	@Column(name = "option_3")
	private String option_3;
	
	@Column(name = "option_4")
	private String option_4;
	
	@Column(name = "start_date")
	private String start_date;
	
	@Column(name = "end_date")
	private String end_date;
	
	@Column( name ="userType")
	private String userType;

	@Column( name ="surveyId")
	private String surveyId;
	
	@Column(name="surveyImg")
	private String surveyImg;
}
