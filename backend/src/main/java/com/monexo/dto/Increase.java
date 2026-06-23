package com.monexo.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Increase {
	
	 public String phoneNumber;
	 public String Name;
	 public Boolean isSIP;
	 public Boolean isMIP;
	 public Boolean isFunded;
	 public Boolean isAutoInvest;
	 public String email;
	 public String customerId;
	 public int amount;
	 public String imageUrl;
	 public String linkStatus;
	 public String ifsc;

}
