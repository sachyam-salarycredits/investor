package com.monexo.dto.pdn.resp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MerchantPreDebitNotificationResp {
	 MetaData metaData;
	 ResourceData resourceData;
}