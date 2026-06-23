package com.monexo.request;

import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class SalesforceEventRequest {

	public String date;
    public ArrayList<Monsiptran> monsiptrans;
    public ArrayList<Invloancount> invloancount;
	
}
