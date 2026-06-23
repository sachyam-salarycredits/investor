package com.monexo.dto.vm.req;


import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@Setter
@Getter
@ToString
public class MsgBdy {
	 private String virAdd;
	 private String txnId;
	 private String timeStamp;
	 private String terminalID;
	 private String subMerchantID;
	 private String payerVirAddr;
	 private String operationName;
	 private String mobileNo;
	 private String merchantID;
	 private String deviceID;
	 private String channel;
	 private String appVersion;
}