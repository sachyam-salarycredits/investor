package com.monexo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class InactiveCustomer {
	
	public String phoneNumber;
    public String name;
    public String cid;
    public double availableBalance;
    public String profileImageUrl;
}
