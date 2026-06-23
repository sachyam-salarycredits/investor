package com.monexo.dto.pdn.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MerchantPreDebitNotificationReq{
    public String operationName;
    public String txnId;
    public String mobileNo;
    public String deviceOS;
    public String deviceIp;
    public String mandateName;
    public String deviceAppName;
    public String deviceType;
    public String deviceLocation;
    public String deviceCapability;
    public String deviceId;
    public String geoCode;
    public String uniqueMandateNumber;
    public String amount;
    public String payeeVirtualAddress;
    public String channel;
    public String seqNumber;
    public String appVersion;
    public String timeStamp;
    public String merchantId;
    public String subMerchantId;
    public String terminalId;
}
