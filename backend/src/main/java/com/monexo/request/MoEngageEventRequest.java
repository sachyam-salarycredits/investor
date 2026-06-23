package com.monexo.request;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MoEngageEventRequest {

	private String type;
	private String customer_id;
	private List<MoActions> actions;
}
