package com.monexo.dto.upi.callback;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Response {
	 private String MerchantCredential;
	 private String ResCode;
	 private String PayerMobileNumber;
	 private String TxnType;
	 private String SubMerchantID;
	 private String OperationName;
	 private String OrgTxnTimeStamp;
	 private String HMAC;
	 private String Amount;
	 private String PayeeMobileNumber;
	 private String PayerVirAddr;
	 private String PayeeVirAddr;
	 private String MerchantID;
	 private String OrgCustRefId;
	 private String OrgTxnRefId;
	 private String TimeStamp;
	 private String TxnId;
	 private String Remarks;
	 private String UMN;
	 private String txnRefId;
	 private String TerminalID;
	 private String ResDesc;
	 private String OrgTxnId;
	 private String PayerAccountNo;
}