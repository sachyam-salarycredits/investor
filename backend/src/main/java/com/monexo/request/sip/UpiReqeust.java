package com.monexo.request.sip;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class UpiReqeust {

	private String customerId;
	private String custVirAdd;
	private String authMode;
	private String startDate;
	private String endDate;
	private String amount;
	private String firstName;
	private String secondName;
	private int presDate;
}
