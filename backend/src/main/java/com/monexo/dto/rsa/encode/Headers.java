package com.monexo.dto.rsa.encode;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Headers {
	 private String alg;
	 private String typ;
	 private String kid;
}
