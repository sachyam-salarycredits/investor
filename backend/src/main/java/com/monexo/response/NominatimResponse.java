package com.monexo.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NominatimResponse {
	
	
	private String lat;
	private String lon;
	private String display_name 	 	;
	private NominatimAddress address;
	private String error;
}
   