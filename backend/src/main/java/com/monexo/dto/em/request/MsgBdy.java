package com.monexo.dto.em.request;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy {
	 private String UMN;
	 private String txnRefId;
	 private String txnId;
	 private String timeStamp;
	 private String terminalID;
	 private String subMerchantID;
	 private String remarks;
	 private String refURL;
	 private String payerVirAddr;
	 private String payeeVirAdd;
	 private String payeeTransferType;
	 private String payeeAccNo;
	 private String operationName;
	 private String mobileNo;
	 private String merchantID;
	 private String merchantCredential = null;
	 private String location;
	 private String ipAddress;
	 private String HMAC;
	 private String geoCode;
	 private String expdate;
	 private String devType;
	 private String deviceOS;
	 private String deviceID;
	 private String devCapability;
	 private String channel;
	 private String appVersion;
	 private String appName;
	 private String amount;
}
