package com.monexo.service;

import com.monexo.request.CustomerIdRequest;
import com.monexo.request.DeleteUserAPIRequest;
import com.monexo.response.ResponsePacket;

public interface CustomerIdService {
	
	ResponsePacket<Object> verifyOtp(CustomerIdRequest cidRequest);

	ResponsePacket<Object> referByMail(CustomerIdRequest cidRequest);
	
	ResponsePacket<Object> deleteUserOnUat(DeleteUserAPIRequest cidRequest);
	
	ResponsePacket<Object> getVideosData(String userType);

	ResponsePacket<Object> getSurveyData(String userType,String customer_id);

	ResponsePacket<Object> getQuizData(String userType,String customer_id);
}
