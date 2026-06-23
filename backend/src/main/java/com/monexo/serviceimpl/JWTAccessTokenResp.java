package com.monexo.serviceimpl;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class JWTAccessTokenResp {
	 private String access_token;
	 private float expires_in;
	 private String scope;
	 private String token_type;

}
