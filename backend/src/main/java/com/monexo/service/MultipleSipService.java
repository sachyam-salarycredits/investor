package com.monexo.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.monexo.response.MultipleSipResponse;
import com.monexo.response.ResponsePacket;

public interface MultipleSipService {
	
	ResponsePacket<Object> multipleSipData(String customerId);
	ResponsePacket<String> uploadNachResponse(MultipartFile nachExcel);

}
