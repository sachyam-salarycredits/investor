package com.monexo.response;

import java.util.List;

import javax.persistence.Column;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class QuizDataDTO {
	
	private String answers;
	
	private String question;
	
	private List<String> option;
	
	private String start_date;
	
	private String end_date;
	
	private String userType;
	
	private String quizId;
	
	private String quizImage;
}
