package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NominatimAddress {

	private String postcode;
	private String state_district;
	private String district;
}
