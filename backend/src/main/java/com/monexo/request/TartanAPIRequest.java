package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class TartanAPIRequest {
	
	private String category;
	private String type;
	private String applicationId;
	private TartanData data;
}
