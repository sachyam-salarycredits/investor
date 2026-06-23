package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeWebhookresponse {
	private Data data;
	private String event_time;
	private String type;
	
}
