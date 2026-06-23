package com.monexo.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.UserDetails;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.UserDetailsREsponce;


@Service
public class CustomerIdsService {
	private static final Logger logger = LogManager.getLogger(CustomerIdsService.class);

	@Autowired
	private SalesforceService salesforceService;
	
	@Autowired 
	private UserDetailRepository userDetailRepository;
	
	
	public ResponsePacket<Object> getlistofIds(String phoneNumber , boolean isInvetser) {
		List<UserDetails> customerIdListByPhonenumber;
		if(isInvetser) {
			customerIdListByPhonenumber = userDetailRepository.getCustomerIdListByPhonenumberAndInverter(phoneNumber);		
		}else {
			customerIdListByPhonenumber = userDetailRepository.getPartnerListByPhonenumber(phoneNumber);
		}
	 
	 List<UserDetailsREsponce> details =  new ArrayList<>();
	  for(UserDetails userDetails : customerIdListByPhonenumber) {
		  UserDetailsREsponce userDetailsREsponce = new UserDetailsREsponce();
		  userDetailsREsponce.setCustomerId(userDetails.getCustomerId());
		  userDetailsREsponce.setFullName(userDetails.getFullName());
		  userDetailsREsponce.setEmail(userDetails.getEmail());
		  userDetailsREsponce.setPanId(userDetails.getPanDetails().getPan());
		  details.add(userDetailsREsponce);
			logger.info("UserDetails :: "+details);

			/*
			 * try { final List<UserDetailsREsponce> listOfcutomerIds = details; Runnable r
			 * = () -> { salesforceService.pushListOfCustomerIds(listOfcutomerIds); };
			 * Thread t = new Thread(r); t.start(); } catch (Exception e) {
			 * e.printStackTrace(); logger.error("Error " + e.getMessage(), e); }
			 */
	}
	  ResponsePacket<Object> responseData = new ResponsePacket<Object>();
	 if (!details.isEmpty()) {
		 responseData.setStatusCode(MonexoConstant.statusCode.get("200"));
		 responseData.setData(details);
		 responseData.setMessage(MonexoConstant.FETCHED_LIST_CUSTOMERIDS);
	}else {
		responseData.setStatusCode(MonexoConstant.statusCode.get("204"));
		responseData.setMessage(MonexoConstant.PLEASE_ENTER_VALID_PHONENUMBER);
	}
	return responseData;
		
	}

}
