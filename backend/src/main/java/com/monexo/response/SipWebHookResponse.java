package com.monexo.response;

import com.google.gson.Gson;
import com.monexo.entity.sip.Sip;

public class SipWebHookResponse {
	private String id;
	private Sip data;
	private String type;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public Sip getData() {
		return data;
	}
	public void setData(Sip data) {
		this.data = data;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	@Override
	public String toString() {
		return "SipWebHookResponse [id=" + id + ", data=" + new Gson().toJson(data) + ", type=" + type + "]";
	}
	
	
	
	

}
