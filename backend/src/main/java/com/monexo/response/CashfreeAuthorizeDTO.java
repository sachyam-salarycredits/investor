package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CashfreeAuthorizeDTO {
	private String token;
	private int	 expiry;
}
