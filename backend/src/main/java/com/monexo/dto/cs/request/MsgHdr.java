package com.monexo.dto.cs.request;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MsgHdr{
    public HdrFlds hdrFlds;
    public Frm frm;
}