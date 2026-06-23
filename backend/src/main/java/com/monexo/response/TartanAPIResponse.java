package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class TartanAPIResponse {
	
	private String endUserId;
	private TartanResponse response;
	private String applicationId;

}
