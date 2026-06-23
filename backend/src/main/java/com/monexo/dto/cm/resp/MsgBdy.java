package com.monexo.dto.cm.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy {
	 private String operationName;
	 private String mandateOperation = null;
	 private String mandateCreatedAs = null;
	 private String txnId;
	 private String custRefId;
	 private String txnRefId;
	 private String UMN;
	 private String resCode;
	 private String resDesc;
	 private String timeStamp;
	 private String HMAC;
}
