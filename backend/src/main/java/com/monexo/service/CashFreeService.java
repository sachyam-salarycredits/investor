package com.monexo.service;

import com.monexo.entity.OrderDetails;
import com.monexo.request.CashFreeOrderRequest;
import com.monexo.response.ResponsePacket;

public interface CashFreeService {
	
	ResponsePacket<Object> orderCreate(CashFreeOrderRequest request,boolean isPartnerPaymentLink,String partnerId);
	ResponsePacket<OrderDetails> getOrderById(String orderId);
	ResponsePacket<Object> getFirstFundtransfer(String customerId);
}
