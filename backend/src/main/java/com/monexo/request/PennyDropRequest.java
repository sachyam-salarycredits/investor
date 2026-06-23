package com.monexo.request;

import javax.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PennyDropRequest {
	
	@NotEmpty(message = "cid should no be null or empty")
	private String cid;
	
	@NotEmpty(message = "fullName should no be null or empty")
	private String fullName;
	
	@NotEmpty(message = "ifscCode should no be null or empty")
	private String ifscCode;
	
	@NotEmpty(message = "accountNum should no be null or empty")
	private String accountNum;
	
	@NotEmpty(message = "bankName should no be null or empty")
	private String bankName;
	
	@NotEmpty(message = "branchName should no be null or empty")
	private String branchName;
	
	private String referBy;
	
	private String phoneNumber;

}
