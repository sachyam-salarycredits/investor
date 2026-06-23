package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class AppsFlyRequest {
	
	 private String appsflyer_id;
	 private String advertising_id;
	 private String eventName;
	 private String eventValue;
	 private String eventCurrency;
	 private String ip;
	 private String eventTime;
     private String customer_user_id;
}
