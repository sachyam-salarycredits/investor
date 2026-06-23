package com.monexo.service;

import java.util.List;

import com.monexo.entity.MipOption;
import com.monexo.entity.MipPartner;
import com.monexo.request.CommonRequest;
import com.monexo.request.MipRequest;
import com.monexo.response.ResponsePacket;

public interface MipService {

	List<MipOption> getMipDetails() throws Exception;
	ResponsePacket<Object> saveMipDetails(MipRequest mipRequest) throws Exception;
	
	ResponsePacket<Object> savePartnerList(List<MipPartner> list) throws Exception;
	ResponsePacket<Object> mipTongleUpdate(CommonRequest commonRequst) throws Exception;
	
	ResponsePacket<Object> getMipDetail(String customerId ) throws Exception;
}
