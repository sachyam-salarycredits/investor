package com.monexo.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class FlyyReferRequestDTO {
	
	public String type;
    public String name;
    public String ext_user_id;
    public String referrer_ext_user_id;

}
