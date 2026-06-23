package com.monexo.request;

import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class SipToggleReq {
	

	private String customerId;
	
	private boolean sipFlag;
	private String authMode;
	private String sipType;
	private String sipNum;

}
