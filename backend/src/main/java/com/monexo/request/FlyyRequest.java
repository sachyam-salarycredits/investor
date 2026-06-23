package com.monexo.request;

import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FlyyRequest {

	private String ext_user_id;
	
	private String event_key;
	
	//private Double event_data;
	
	private Object event_data;
	
	private String firebase_token;

	@Override
	public String toString() {
		return "FlyyRequest JSON :: "+new Gson().toJson(this);
	}

}
