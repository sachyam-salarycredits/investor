package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class DashboardSummaryRequest {
	
	private String customerId;
	private String filterByMonthValue;
	private String filterByYearValue;

}
