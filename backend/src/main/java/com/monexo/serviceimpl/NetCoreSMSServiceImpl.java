package com.monexo.serviceimpl;

import java.util.Random;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.OtpVerification;
import com.monexo.exception.InvalidRequestException;
import com.monexo.proxy.NetCoreSMSClient;
import com.monexo.request.OTPRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.service.NetCoreSMSService;

@Service
public class NetCoreSMSServiceImpl implements NetCoreSMSService {
	private static final Logger logger = LogManager.getLogger(PanServiceImpl.class);

	@Autowired
	private NetCoreSMSClient client;

	@Value("${netcore.sms.feedid}")
	private String feedid;

	@Value("${netcore.sms.username}")
	private String username;

	@Value("${netcore.sms.password}")
	private String password;

	@Value("${netcore.sms.senderid}")
	private String senderid;

	@Override
	public ResponsePacket<Object> sendOtp(OTPRequest request) throws InvalidRequestException {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		String text = getOtpText();
		if (null != request) {
			this.client.sendOtp(feedid, request.getMobileNumber(), text, username, password, senderid);
		}
		OtpVerification vertifaction = new OtpVerification();
		String substring = StringUtils.substringBetween(text, "Your verification code is ", ".  Thank you for");
		vertifaction.setMobileOtp(substring);
		vertifaction.setMobileNumber(request.getMobileNumber());
		logger.info("verification :: "+vertifaction);
		//otpverificationRepo.save(vertifaction);
		data.setStatusCode(MonexoConstant.statusCode.get("200"));
		data.setMessage(MonexoConstant.OTP_SENT_SUCCESSFULLY);
		return data;
	}

	private String getOtpText() {
		StringBuilder sb = new StringBuilder();
		sb.append("Your verification code is ");
		Random rnd = new Random();
		int number = rnd.nextInt(999999);
		String formattedNumber = String.format("%06d", number);
		sb.append(formattedNumber);
		sb.append(".  Thank you for choosing us. -Monexo");
		logger.info("OTP Message :: {} ", sb.toString());
		return sb.toString();
	}

}
