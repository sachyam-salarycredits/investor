package com.monexo.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SurveyDataDTO {

	private String question;
	
	private List<String> option;
	
	private String start_date;
	
	private String end_date;
	
	private String userType;
	
	private String surveyId;
	
	private String surveyImg;
}
