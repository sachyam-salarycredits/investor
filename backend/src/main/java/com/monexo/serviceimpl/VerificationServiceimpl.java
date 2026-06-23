package com.monexo.serviceimpl;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.OtpVerification;
import com.monexo.request.VerifyOTPRequest;
import com.monexo.response.ResponsePacket;

@Service
public class VerificationServiceimpl {
	private static final Logger logger = LogManager.getLogger(VerificationServiceimpl.class);


	public ResponsePacket<Object> verifyOtp(VerifyOTPRequest request) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		String otp = request.getOtp();

		 Optional<OtpVerification> findById = Optional.ofNullable(new OtpVerification());
			logger.info("FindById :::: "+findById);

				 //this.otpverificationRepo.findById(mobileNumber);
		 if(findById.isPresent()) {
			 OtpVerification otpVerification = findById.get();
			 String mobileOtp = otpVerification.getMobileOtp();
			 if(null != mobileOtp && mobileOtp.equalsIgnoreCase(otp)) {
				 data.setMessage(MonexoConstant.OTP_VERIFICATION_SUCCESSFUL);
				 data.setStatusCode(MonexoConstant.statusCode.get("200"));
			 } else {
				 data.setMessage(MonexoConstant.INVALID_OTP);
				 data.setStatusCode(MonexoConstant.statusCode.get("400"));
			 }
		 } else {
			 data.setMessage(MonexoConstant.INVALID_MOBILE_NUMBER);
			 data.setStatusCode(MonexoConstant.statusCode.get("400"));
		 }
		return data;
		
	}

}
