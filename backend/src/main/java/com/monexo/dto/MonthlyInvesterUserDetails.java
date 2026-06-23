package com.monexo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class MonthlyInvesterUserDetails{
    public int statusCode;
    public String message;
    public Data data;
}