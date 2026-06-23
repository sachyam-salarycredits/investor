package com.monexo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Lsr{
    public double writeOff;
    public String panNum;
    public double openingBal;
    public double netYield;
    public double netIncRec;
    public double netIncPaid;
    public double netAddWithd;
    public String customerName;
    public String customerId;
    public double closingBalance;
}