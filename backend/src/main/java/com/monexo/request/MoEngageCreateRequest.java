package com.monexo.request;

import java.util.List;
import java.util.Map;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MoEngageCreateRequest {

	private String type;
	private String customer_id;
	private Object attributes;
}
