package com.monexo.dto.pdn.resp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class ResourceData {
	 private String operationName;
	 private String txnId;
	 private String currentSeqNumber = null;
	 private String timeStamp;
	 private String hmac;
}
