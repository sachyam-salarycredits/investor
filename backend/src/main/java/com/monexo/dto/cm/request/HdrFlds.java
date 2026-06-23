package com.monexo.dto.cm.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class HdrFlds {
	 private String timestamp;
	 private String msgId;
	 private String cnvId;
}