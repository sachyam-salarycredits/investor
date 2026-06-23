package com.monexo.dto.cs.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy{
    public String txnId;
    public String timeStamp;
    public String terminalID;
    public String subMerchantID;
    public String orgTxnId;
    public String operationName;
    public String mobileNo;
    public String merchantID;
    public String deviceID;
    public String channel;
    public String appVersion;
}