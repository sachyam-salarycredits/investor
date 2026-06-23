package com.monexo.request;

import lombok.Data;

@Data
public class FlyyUserTokenRequest {
	
	public Boolean is_new;
	
	public String username;
	
	public String extUserId;

}
