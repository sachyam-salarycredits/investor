package com.monexo.response;

import com.monexo.jwt.JwtResponse;

public class CustomerIdResponse {

	private String customerId;
	private JwtResponse jwtResponse;

	public String getCustomerId() {
		return this.customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public JwtResponse getJwtResponse() {
		return jwtResponse;
	}

	public void setJwtResponse(JwtResponse jwtResponse) {
		this.jwtResponse = jwtResponse;
	}

	@Override
	public String toString() {
		return "CustomerIdResponse [customerId=" + customerId + ", jwtResponse=" + jwtResponse + "]";
	}
	

}
