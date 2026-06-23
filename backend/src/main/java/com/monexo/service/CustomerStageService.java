package com.monexo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.UserDetails;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.UserDtailsState;

@Service
public class CustomerStageService {
	private static final Logger logger = LogManager.getLogger(CustomerStageService.class);

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private BankDetailsSaveRepository bankDetailsSaveRepository;

	

	public ResponsePacket<Object> getCustomerstate(String customerId) throws Exception{
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		try {
			UserDtailsState userDtailsState = new UserDtailsState();

			BankDetailsSave finbyCustomerNoInBankForstate = bankDetailsSaveRepository
					.findByCustomerId(customerId);
			UserDetails finbyPersonalDetails = userDetailRepository.findByCustomerId(customerId);
			// PanDTO pandetailsforUser = signUpRepository.pandetailsforUser(customerId);
			// Todo set SignpDetils
			UserDetails userDetails = userDetailRepository.findByCustomerId(customerId);
			Integer state = userDetails.getScreenState().getState();
			logger.info("State :: "+state);

			if (state == 1) {
//			userDtailsState.setSignUpdetails(finbyPersonalDetails);
				userDtailsState.setState(state);
			} else if (state == 2) {
//			userDtailsState.setSignUpdetails(finbyPersonalDetails);
				userDtailsState.setBankDetails(finbyCustomerNoInBankForstate);
				userDtailsState.setState(state);
			} else if (state == 3) {
//			userDtailsState.setSignUpdetails(finbyPersonalDetails);
				logger.info("State :: "+state);
				userDtailsState.setBankDetails(finbyCustomerNoInBankForstate);
				userDtailsState.setState(state);
			} else if (state == 4) {
//			userDtailsState.setSignUpdetails(finbyPersonalDetails);
				logger.info("State :: "+state);
				userDtailsState.setBankDetails(finbyCustomerNoInBankForstate);
				userDtailsState.setState(state);
			}
			responseData.setStatusCode(MonexoConstant.statusCode.get("200"));
			responseData.setData(userDtailsState);
			responseData.setMessage(customerId + " is completed " + state);
		} catch (Exception e) {
			//System.out.println("Error ::: UserController -->CustomerStageService() "+e);
			logger.error("Error "+e.getMessage(),e);
			responseData.setMessage(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			responseData.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
		}
	
		return responseData;

	}
}
