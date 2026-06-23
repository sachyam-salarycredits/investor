package com.monexo.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.monexo.request.GetBankDetailsRequest;
import com.monexo.response.ResponsePacket;

public interface BankDetailService {
	ResponsePacket<Object> getBankDetails(GetBankDetailsRequest request) throws IOException;

	void save(MultipartFile file);
}
