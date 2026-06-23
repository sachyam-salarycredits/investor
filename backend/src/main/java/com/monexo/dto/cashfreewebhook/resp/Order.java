package com.monexo.dto.cashfreewebhook.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Order {
	private String order_id;
	private double order_amount;
	private String order_currency;
	private OrderTags order_tags;
}