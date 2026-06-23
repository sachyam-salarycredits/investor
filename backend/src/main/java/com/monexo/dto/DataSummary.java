package com.monexo.dto;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;

@JsonPropertyOrder({
"usersOnboarded",
"interestPercentage",
"interestEarned",
"customersTopUp",
"customersSIP",
"customersMIP",
"autoInvest",
"amountWithdrawn",
"amountInvested"
})



@Setter
@Getter
public class DataSummary {
	
	public double usersOnboarded;
	public double interestPercentage;
    public double interestEarned;
    public double customersTopUp;
    public double customersSIP;
    public double customersMIP;
    public double autoInvest;
    public double amountWithdrawn;
    public double amountInvested;

}
