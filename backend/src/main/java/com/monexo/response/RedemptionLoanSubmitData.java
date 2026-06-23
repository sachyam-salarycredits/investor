package com.monexo.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RedemptionLoanSubmitData {

	private List<RedemptionLoanSubmitList> loanList;

}
