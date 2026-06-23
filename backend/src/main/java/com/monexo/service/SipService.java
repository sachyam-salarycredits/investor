package com.monexo.service;

import com.monexo.entity.UpiStorageMandateData;
import com.monexo.entity.sip.Sip;
import com.monexo.request.SipToggleReq;
import com.monexo.request.sip.SipReqeust;
import com.monexo.request.sip.UpiReqeust;
import com.monexo.response.ResponsePacket;

public interface SipService {

	Sip getSipDetailsByCustomerIdAndSourceId(SipReqeust sipReqeust) throws Exception;
	Sip saveSip(Sip sip,String customerId,boolean manual) throws Exception;
	Sip saveSipV2(Sip sip,String customerId,boolean manual) throws Exception;
	Sip createLotasPay(SipReqeust sipRequest)throws Exception;	
	Sip createLotasPayV2(SipReqeust sipRequest)throws Exception;
	ResponsePacket<Object> GetSipData(String customerId) throws Exception;
	ResponsePacket<Object> getBankDetailsByCid(String request);
	ResponsePacket<Object> sipToggleUpdate(SipToggleReq sipRequest) throws Exception;
	ResponsePacket<Object> sipToggleUpdateV2(SipToggleReq sipRequest) throws Exception;
	ResponsePacket<Object> validateMandate(UpiReqeust request);
	ResponsePacket<Object> createMandate(UpiReqeust request);
	ResponsePacket<Object> executeMandate(UpiStorageMandateData request);
	ResponsePacket<Object> checkMandateStatus(UpiReqeust request);
	ResponsePacket<Object> cancelSipWithToggle(UpiReqeust request);
	ResponsePacket<Object> predebitNotification(UpiStorageMandateData request);
}
