package com.monexo.request;

public class WebHookPayloadLotasPay {

	private String serialized_response ;

	public String getSerialized_response() {
		return serialized_response;
	}

	public void setSerialized_response(String serialized_response) {
		this.serialized_response = serialized_response;
	}

	@Override
	public String toString() {
		return "{serialized_response:" + serialized_response + "}";
	}

	
}
