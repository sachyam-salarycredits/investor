package com.monexo.service;

import com.monexo.entity.PanDetails;
import com.monexo.exception.InvalidRequestException;
import com.monexo.request.ValidatePanRequest;
import com.monexo.response.ResponsePacket;

public interface PanService {

	ResponsePacket<PanDetails> getPanDetails(ValidatePanRequest request) throws InvalidRequestException, Exception;
	ResponsePacket<PanDetails> tartanPanVerify(ValidatePanRequest request) throws InvalidRequestException, Exception;

}
