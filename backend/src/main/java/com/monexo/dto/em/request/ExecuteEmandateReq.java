package com.monexo.dto.em.request;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class ExecuteEmandateReq {
	 MsgHdr msgHdr;
	 MsgBdy msgBdy;
}
