package com.monexo.dto;

import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class DashBoardSummeryData {
	public ArrayList<LeadersDTO> leaders = new ArrayList<LeadersDTO>();
	public ArrayList<InactiveCustomer> inactiveCustomers = new ArrayList<InactiveCustomer>();
    public DataSummary data_summary;
}
