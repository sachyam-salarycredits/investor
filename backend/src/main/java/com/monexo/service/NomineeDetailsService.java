package com.monexo.service;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.NomineeDetails;
import com.monexo.repository.NomineeDeatailsRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;

@Service
public class NomineeDetailsService {
	private static final Logger logger = LogManager.getLogger(NomineeDetailsService.class);

	@Autowired
	private NomineeDeatailsRepository deatailsRepository;

	@Autowired
	private SalesforceService salesforceService;

	@SuppressWarnings("unused")
	public ResponsePacket<Object> saveNomineeDetails(NomineeDetails details) {
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		NomineeDetails nomineeDetails = deatailsRepository.getNomineeDetailsByCustomerId(details.getCustomerId());
		if (nomineeDetails == null)
			nomineeDetails = new NomineeDetails();
		
		nomineeDetails.setAddress(details.getAddress());
		nomineeDetails.setCustomerId(details.getCustomerId());
		nomineeDetails.setCity(details.getCity());
		nomineeDetails.setDob(details.getDob());
		nomineeDetails.setNomineeFullName(details.getNomineeFullName());
		nomineeDetails.setPincode(details.getPincode());
		nomineeDetails.setState(details.getState());
		nomineeDetails.setRelationship(details.getRelationship());
		nomineeDetails.setPanNumber(details.getPanNumber());
		nomineeDetails.setDob(details.getDob());
		
		try {
			SalesForceResponsePacket sfResponse = salesforceService.pushBankNominee(details);
			msg = sfResponse.getStatusMessage();
			code = sfResponse.getStatusCode();
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
            	deatailsRepository.save(nomineeDetails);
            	data = nomineeDetails;
            	logger.info("DB saved NomineeDetails ::::  ");
            }
        	logger.info("Failed to save DB NomineeDetails ::::  ");            
            return new ResponsePacket<Object>(data,code,msg);
		} catch (Exception e) {
			logger.error("Error "+e.getMessage(),e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_SAVE);
		}	
		
		
	}

	public ResponsePacket<Object> getNomineeDetails(String customerId) {
		 NomineeDetails nomineeDetailsByCustomerId = deatailsRepository.getNomineeDetailsByCustomerId(customerId);
		if (nomineeDetailsByCustomerId != null == true) {
			return new ResponsePacket<Object>(nomineeDetailsByCustomerId, MonexoConstant.statusCode.get("200") ,MonexoConstant.NOMINEEDETAILS);
		} 
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204") ,MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);

	}

}
