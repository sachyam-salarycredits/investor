package com.monexo.service;

import com.monexo.request.PennyDropRequest;
import com.monexo.response.ResponsePacket;

public interface CashfreeBankVerificationService {
	ResponsePacket<Object> verifyBankAC(PennyDropRequest request);
}
