package com.monexo.dto.cs.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class HdrFlds{
    public String timestamp;
    public String msgId;
    public String cnvId;
}