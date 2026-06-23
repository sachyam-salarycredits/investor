package com.monexo.request;

import javax.validation.constraints.NotEmpty;

public class OrderMeta {
	
	@NotEmpty(message = "return_url should not be null or empty")
	private String return_url;
	
	@NotEmpty(message = "notify_url should not be null or empty")
	private String notify_url;

	public String getReturn_url() {
		return return_url;
	}

	public void setReturn_url(String return_url) {
		this.return_url = return_url;
	}

	public String getNotify_url() {
		return notify_url;
	}

	public void setNotify_url(String notify_url) {
		this.notify_url = notify_url;
	}

}
