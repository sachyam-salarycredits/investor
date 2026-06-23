package com.monexo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BusinessIncreaseDTO {
	  public int statusCode;
	  
	  public String message;
	  
	  @JsonProperty("data")
	  public BusinessIncreaseData data;
	
}
