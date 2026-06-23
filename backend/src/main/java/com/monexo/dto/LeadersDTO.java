package com.monexo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class LeadersDTO {
	
	public int rank;
	public int score;
    public String name;
    public String cid;
    public String leaderImageUrl;
}
