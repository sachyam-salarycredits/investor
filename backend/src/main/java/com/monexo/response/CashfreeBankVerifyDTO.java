package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeBankVerifyDTO {

	private String nameAtBank;
	private String refId;
	private String bankName;
	private String utr;
	private String city;
	private String branch;
	private int micr;
	private String nameMatchScore;
	private String nameMatchResult;
}
