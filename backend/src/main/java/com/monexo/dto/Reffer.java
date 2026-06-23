package com.monexo.dto;


import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@JsonPropertyOrder({
"statements",
"phoneNumber",
"Name",
"email",
"customerId",
"isPartner",
"isInvestor",
"isEmployee",
"isBorrower",
"IFSC"
})


@Getter
@Setter
@ToString
public class Reffer{
	@JsonProperty("statements")
	public List<Statements> statements = new ArrayList<Statements>();
    public String phoneNumber;
    public String Name;
    public String email;
    public String customerId;
    public String profileImageUrl;
    public Boolean isPartner;
    public Boolean isInvestor;
    public Boolean isEmployee;
    public Boolean isBorrower;
    public String IFSC;
    public String linkStatus;
}