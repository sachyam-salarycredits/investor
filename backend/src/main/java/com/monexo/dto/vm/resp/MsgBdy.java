package com.monexo.dto.vm.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgBdy {
	 private String operationName;
	 private String verifiedName;
	 private String txnRefId;
	 private String code;
	 private String type;
	 private String IFSC;
	 private String accType;
	 private String IIN;
	 private String ptype;
	 private String mid;
	 private String sid;
	 private String tid;
	 private String merchantType;
	 private String merchantGenre;
	 private String onBoardingType;
	 private String brand;
	 private String legal;
	 private String franchise;
	 private String subCode;
	 private String ownershiptype;
	 private String txnId;
	 private String resCode;
	 private String resDesc;
	 private String timeStamp;
	 private String verifiedFlag;
	 private String HMAC;
}
