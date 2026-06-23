package com.monexo.marketplace.response;

import lombok.Data;

@Data
public class UserTokenResponse {

	public boolean success;
	public String response_code;
	public String entity;
	public String ext_user_id;
	public String token;
	public String device_id;

}
