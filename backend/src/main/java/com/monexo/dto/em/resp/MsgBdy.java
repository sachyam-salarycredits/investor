package com.monexo.dto.em.resp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy {
	 private String operationName = null;
	 private String txnId;
	 private String txnRefId;
	 private String custRefId;
	 private String resCode;
	 private String resDesc;
	 private String timeStamp;
	 private String HMAC;
}
