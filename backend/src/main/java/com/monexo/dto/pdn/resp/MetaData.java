package com.monexo.dto.pdn.resp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MetaData {
	 private String status;
	 private String message;
	 private String version;
	 private String service;
	 private String code;
	 private String time;
}