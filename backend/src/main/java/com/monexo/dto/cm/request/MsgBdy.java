package com.monexo.dto.cm.request;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy {
	 private String validityStart;
	 private String validityEnd;
	 private String UMN;
	 private String txnId;
	 private String timeStamp;
	 private String terminalID;
	 private String subMerchantID;
	 private String shareToPayee;
	 private String ruleValue;
	 private String ruleType;
	 private String revokable;
	 private String refURL;
	 private String refCategory;
	 private String QRTxnRefID;
	 private String QRTxnID;
	 private String purposeCode;
	 private String PIN;
	 private String payerAddr;
	 private String payeeAddr;
	 private String payeeAccNo;
	 private String operationName;
	 private String mobileNo;
	 private String merchantID;
	 private String mandateRemarks;
	 private String mandateOperation;
	 private String mandateName;
	 private String mandateCreatedAs;
	 private String location;
	 private String ipAddress;
	 private String initiationMode;
	 private String geocode;
	 private String frequencyPattern;
	 private String deviceOS;
	 private String deviceID;
	 private String dataKI;
	 private String dataCode;
	 private String credType;
	 private String channel;
	 private String blockFund;
	 private String appName;
	 private String amountRule;
	 private String amount;
}
