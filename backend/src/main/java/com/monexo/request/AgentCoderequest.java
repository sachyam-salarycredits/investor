package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AgentCoderequest {

	private String customerId;
	private String agentCode;
	private String referCode;
}
