package com.monexo.dto.rsa.encode;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Payload {
	 private String jti;
	 private String sub;
	 private String iss;
	 private String aud;
	 private String exp;	 
}
