package com.monexo.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class IVEDRequest {
	
	private String dataToEncrypt; 
	private String secretHexKey; 
	private String hexIv;
	private String encryptedPayload;
}
