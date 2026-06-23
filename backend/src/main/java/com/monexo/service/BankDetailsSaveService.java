package com.monexo.service;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.BankDetailsSave;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;

@Service
public class BankDetailsSaveService {
	@Autowired
	private BankDetailsSaveRepository bankDetailsSaveRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	SalesforceService salesforceService;
	
	private static final Logger logger = LogManager.getLogger(BankDetailsSaveService.class);

	public ResponsePacket<Object> saveBankDetails(BankDetailsSave bankDetailsSave) throws Exception {
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {
			if (bankDetailsSave.getIfscCode() == null) {
				throw new Exception(MonexoConstant.IFSC_CODE);

			}
			if (bankDetailsSave.getAccountNumber() == null) {
				throw new Exception(MonexoConstant.BANK_ACCOUNT_MANDETORY);

			}
			BankDetailsSave findByCustomerId = bankDetailsSaveRepository.findByCustomerId(bankDetailsSave.getCustomerId());
			if (findByCustomerId == null) 
				findByCustomerId = new BankDetailsSave();
			findByCustomerId.setAccountNumber(bankDetailsSave.getAccountNumber());
			findByCustomerId.setAccountType(bankDetailsSave.getAccountType());
			findByCustomerId.setAcountHolderName(bankDetailsSave.getAcountHolderName());
			findByCustomerId.setAddress(bankDetailsSave.getAddress());
			findByCustomerId.setBankName(bankDetailsSave.getBankName());
			findByCustomerId.setBranchName(bankDetailsSave.getBranchName());
			findByCustomerId.setCustomerId(bankDetailsSave.getCustomerId());
			findByCustomerId.setIfscCode(bankDetailsSave.getIfscCode());
			findByCustomerId.setMicrCode(bankDetailsSave.getMicrCode());

			SalesForceResponsePacket sfResponse = salesforceService.saveBankDetails(findByCustomerId);
			msg = sfResponse.getStatusMessage();
			code = sfResponse.getStatusCode();
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
				userDetailRepository.updateState(bankDetailsSave.getCustomerId(), 2);
				BankDetailsSave save = bankDetailsSaveRepository.save(findByCustomerId);
				data = save;
				logger.info("DB saved BankDetailsSave ::  ");
				
			}else {
				logger.info("fail to save db BankDetailsSave ::  ");
			}
		} catch (Exception e) {
			logger.error( "BankDetailsSaveService Error ::: "+e.getMessage(),e);
			code = "204";
			msg = MonexoConstant.FAILED_TO_SAVE;
			
		}
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("Response" + response);
		return response;

	}

}