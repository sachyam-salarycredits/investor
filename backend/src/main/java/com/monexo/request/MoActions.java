package com.monexo.request;

import org.json.JSONObject;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MoActions {

	private String action;
	private Object attributes;
}
