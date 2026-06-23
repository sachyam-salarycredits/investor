package com.monexo.dto.cs.request;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MerchantCheckTxnStatusReq{
    public MsgHdr msgHdr;
    public MsgBdy msgBdy;
}