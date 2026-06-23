package com.monexo.service;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.repository.OfficeAddressRepository;
import com.monexo.repository.ResidenceAddressRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.serviceimpl.PanServiceImpl;

@Service
public class UpdateUserAddressService {
	private static final Logger logger = LogManager.getLogger(PanServiceImpl.class);

	@Autowired
	private OfficeAddressRepository officeAddressRepository;

	@Autowired
	private ResidenceAddressRepository addressRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	private SalesforceService salesforceService;


	public ResponsePacket<Object> updateofficeAddress(OfficeAddress address) throws Exception {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {
			if (address.getCustomerId() == null) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			String getcustomerid = userDetailRepository.getcustomerid(address.getCustomerId());
			if (getcustomerid == null) {
				throw new Exception("Record Does Not Exist please Provide Customer Id");
			}
			OfficeAddress officeAddressByCustomerId = officeAddressRepository
					.getOfficeAddressByCustomerId(address.getCustomerId());
			if (officeAddressByCustomerId == null) {
				officeAddressByCustomerId = new OfficeAddress();
			}

			officeAddressByCustomerId.setCity(address.getCity());
			officeAddressByCustomerId.setDoorNo(address.getDoorNo());
			officeAddressByCustomerId.setFlatNo(address.getFlatNo());
			officeAddressByCustomerId.setPincode(address.getPincode());
			officeAddressByCustomerId.setState(address.getState());
			officeAddressByCustomerId.setDepartment(address.getDepartment());
			officeAddressByCustomerId.setDesignation(address.getDesignation());
			officeAddressByCustomerId.setCustomerId(address.getCustomerId());

			
			try {
				SalesForceResponsePacket sfResponse = salesforceService.updateOfficeAddress(address);
				msg = sfResponse.getStatusMessage();
				code = sfResponse.getStatusCode();
				if (!TextUtils.isBlank(code) && code.equals("200")) {
					officeAddressRepository.save(officeAddressByCustomerId);	
					data = officeAddressByCustomerId;
					logger.info("DB saved officeAddress ::::  ");
					
				}else {
					logger.info("Failed to save DB officeAddress ::::  ");
					
				}
			} catch (Exception e) {
				code = "400";
				msg = MonexoConstant.FAILED;
				
			}


		} catch (Exception e) {
			logger.error("Error ::: "+e.getLocalizedMessage()+"  " + e);
			code = "400";
			msg = MonexoConstant.FAILED;
		}
		responseData.setData(data);
		responseData.setMessage(msg);
		responseData.setStatusCode(code);
		logger.info("Resposne ::: "+responseData);
		return responseData;
	}

	public ResponsePacket<Object> updateResidentAddress(ResidenceAddress address) throws Exception {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;

		try {
			if (address.getCustomerId() == null) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			String getcustomerid = userDetailRepository.getcustomerid(address.getCustomerId());
			if (getcustomerid == null) {
				throw new Exception("Record Does Not Exist please Provide Customer Id");
			}
			ResidenceAddress residenceAddressByCustomerId = addressRepository
					.getResidenceAddressByCustomerId(address.getCustomerId());
			if (residenceAddressByCustomerId == null) {
				residenceAddressByCustomerId = new ResidenceAddress();
			}
			residenceAddressByCustomerId.setCity(address.getCity());
			residenceAddressByCustomerId.setDoorNo(address.getDoorNo());
			residenceAddressByCustomerId.setFlatNo(address.getFlatNo());
			residenceAddressByCustomerId.setPincode(address.getPincode());
			residenceAddressByCustomerId.setState(address.getState());
			residenceAddressByCustomerId.setCustomerId(address.getCustomerId());
			try {
				SalesForceResponsePacket sfResponse = salesforceService.pushResidenceAddress(residenceAddressByCustomerId);
				msg = sfResponse.getStatusMessage();
				code = sfResponse.getStatusCode();
				if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
					officeAddressRepository.save(residenceAddressByCustomerId);
					data = residenceAddressByCustomerId;
					logger.info("DB saved residenceAddress ::  ");
					
				}else {
					logger.info("Failed to save DB residenceAddress ::  " + residenceAddressByCustomerId);
					
				}
			} catch (Exception e) {
				code = "400";
				msg = MonexoConstant.FAILED;
			}

		} catch (Exception e) {
			logger.error("Error ::: "+e.getLocalizedMessage()+"  " + e);
			code = "400";
			msg = MonexoConstant.FAILED;
		}
		responseData.setData(data);
		responseData.setMessage(msg);
		responseData.setStatusCode(code);
		logger.info("Resposne ::: "+responseData);
		return responseData;
	}

}
