package com.monexo.service;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.enm.OrderStatus;
import com.monexo.entity.AadharVerificationDetails;
import com.monexo.entity.AutoInvestment;
import com.monexo.entity.ChequeDeposit;
import com.monexo.entity.FundsTransfer;
import com.monexo.entity.Mip;
import com.monexo.entity.SipToggle;
import com.monexo.entity.StatusTable;
import com.monexo.repository.AadharVerificationRepository;
import com.monexo.repository.AuthorizedSignatoryRepository;
import com.monexo.repository.AutoInvestmentRepository;
import com.monexo.repository.ChequeDepositRepository;
import com.monexo.repository.FileuploadRepository;
import com.monexo.repository.FundsTransferRepository;
import com.monexo.repository.MipRepository;
import com.monexo.repository.NomineeDeatailsRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.SipToggleRepository;
import com.monexo.repository.StatusTableRepository;
import com.monexo.response.ResponsePacket;

@Service
public class StatusCheckService {
	

	@Autowired
	private AadharVerificationRepository adhaarverificationRepository;

	@Autowired
	private AuthorizedSignatoryRepository authorizedSignatoryRepository;
	
	@Autowired
	private FileuploadRepository fileuploadRepository;

	@Autowired
	private AutoInvestmentRepository autoInvestmentRepository;

	@Autowired
	private FundsTransferRepository FundsTransferRepository;

	@Autowired
	private MipRepository MipRepository;

	@Autowired
	private NomineeDeatailsRepository deatailsRepository;
	@Autowired
	private StatusTableRepository statusTableRepository;

	@Autowired
	private ChequeDepositRepository chequeDepositRepository;
	@Autowired
	private SipRepository sipRepository;
	
	@Autowired
	private SipToggleRepository sipToggleRepository;
	
	private static final Logger logger = LogManager.getLogger(StatusCheckService.class);

	public ResponsePacket<Object> statusCheck(String customerId) {
		try {
			StatusTable statusTable = statusTableRepository.findByCustomerId(customerId);
			if (statusTable == null)
				statusTable = new StatusTable();

			Map<String, String> result = new HashMap<String, String>();

			if (customerId != null) {
				statusTable.setCustomerId(customerId);
				//String checkAdhaar = adhaarverificationRepository.checkAdhaar(customerId);
				AadharVerificationDetails checkAdhaar = adhaarverificationRepository.checkAdhaarByFacmatch(customerId);
				if (checkAdhaar != null) {
						if(checkAdhaar.isFacematch() == true && Integer.parseInt(checkAdhaar.getFacematchScore())>= 75) {
							statusTable.setAdhaarVerificationDetails("1");
							result.put("kyc", "1 ");
						} else {
							statusTable.setAdhaarVerificationDetails("2");
							result.put("kyc", "2");
						}	
				}else {
					statusTable.setAdhaarVerificationDetails("0");
					result.put("kyc", "0");
				} 
				
//				String statusCheckAuthorizedSignatory = authorizedSignatoryRepository
//						.statusCheckAuthorizedSignatory(customerId);   s3 url stored in fileupload so get data from fileupload
				String statusCheckAuthorizedSignatory = fileuploadRepository.findByCustomerId(customerId);
				if (statusCheckAuthorizedSignatory != null) {
					statusTable.setAuthorizedSignatory("1");
					result.put("authorizedSignatory", "1");
				} else {
					statusTable.setAuthorizedSignatory("0");
					result.put("authorizedSignatory", "0");
				}
				String statusCheckAutoInvestment = autoInvestmentRepository.statusCheckAutoInvestment(customerId);
				if (statusCheckAutoInvestment != null) {
					statusTable.setAutoInvestment("1");
					result.put("autoInvestment", "1");
				} else {
					statusTable.setAutoInvestment("0");
					result.put("autoInvestment", "0");
				}
				
				FundsTransfer statusCheckFundTransfer = FundsTransferRepository.statusCheckFundTransfer(customerId);
				ChequeDeposit chequeDeposit = chequeDepositRepository.findByCustomerId(customerId);
				if ((statusCheckFundTransfer != null && statusCheckFundTransfer.getOrderStatus().name().equals(OrderStatus.SUCCESS.name()) )|| chequeDeposit != null) {
					statusTable.setFundTransfer("1");
					
					result.put("fundTransfer", "1");
				} else {
					statusTable.setFundTransfer("0");
					result.put("fundTransfer", "0");
				}
				String statusCheckmip = MipRepository.statusCheckmip(customerId);
				if (statusCheckmip != null) {
					statusTable.setMip("1");
					result.put("mip", "1");
				} else {
					statusTable.setMip("0");
					result.put("mip", "0");
				}
				String statusCheckNominee = deatailsRepository.statusCheckNominee(customerId);
				if (statusCheckNominee != null) {
					statusTable.setNominee("1");
					result.put("nominee", "1");
				} else {
					statusTable.setNominee("0");
					result.put("nominee", "0");
				}

				String sipStatus = sipRepository.getStatusByCustomerId(customerId);
				if (!TextUtils.isEmpty(sipStatus) && sipStatus.equalsIgnoreCase(MonexoConstant.SIP_SUBMITTED)) {
					statusTable.setSip("1");
					result.put("sip", "1");
				} else {
					statusTable.setSip("0");
					result.put("sip", "0");
				}
				String videoStatus =statusTable.getYoutube_video();
					result.put("videoStatus", videoStatus);
					
				logger.info("DB saved Result of customerId status ::::  "+result);
				logger.info("DB saved statusTable of customerId status ::::  "+statusTable);

				statusTableRepository.save(statusTable);
				return new ResponsePacket<Object>(result, MonexoConstant.statusCode.get("200"), MonexoConstant.DATA_SAVED);
				
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error( "StatusCheckService Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED_TO_SAVE);
		}
		return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("400"), MonexoConstant.PLEASE_TRY_AGAIN);
	}
	
	public ResponsePacket<Object> statusCheckV2(String customerId) {
		try {
			StatusTable statusTable = statusTableRepository.findByCustomerId(customerId);
			if (statusTable == null)
				statusTable = new StatusTable();

			Map<String, String> result = new HashMap<String, String>();

			if (customerId != null) {
				statusTable.setCustomerId(customerId);
				//String checkAdhaar = adhaarverificationRepository.checkAdhaar(customerId);
				AadharVerificationDetails checkAdhaar = adhaarverificationRepository.checkAdhaarByFacmatch(customerId);
				if (checkAdhaar != null) {
						if(checkAdhaar.isFacematch() == true && Integer.parseInt(checkAdhaar.getFacematchScore())>= 75) {
							statusTable.setAdhaarVerificationDetails("1");
							result.put("kyc", "1 ");
						} else {
							statusTable.setAdhaarVerificationDetails("2");
							result.put("kyc", "2");
						}	
				}else {
					statusTable.setAdhaarVerificationDetails("0");
					result.put("kyc", "0");
				} 
				
//				String statusCheckAuthorizedSignatory = authorizedSignatoryRepository
//						.statusCheckAuthorizedSignatory(customerId);   s3 url stored in fileupload so get data from fileupload
				String statusCheckAuthorizedSignatory = fileuploadRepository.findByCustomerId(customerId);
				if (statusCheckAuthorizedSignatory != null) {
					statusTable.setAuthorizedSignatory("1");
					result.put("authorizedSignatory", "1");
				} else {
					statusTable.setAuthorizedSignatory("0");
					result.put("authorizedSignatory", "0");
				}
				AutoInvestment statusCheckAutoInvestment = autoInvestmentRepository.statusAutoInvestment(customerId);
				if (statusCheckAutoInvestment == null) {
					statusTable.setAutoInvestment("0");
					result.put("autoInvestment", "0");
				}else {
					Boolean isEnabled = statusCheckAutoInvestment.getEnable();
					logger.info("is ENabled ::::::::: "+isEnabled);
					if (isEnabled == null || isEnabled) {
							statusTable.setAutoInvestment("1");
							result.put("autoInvestment", "1");
					} else {
						statusTable.setAutoInvestment("0");
						result.put("autoInvestment", "0");
					}
				}
				
				
				FundsTransfer statusCheckFundTransfer = FundsTransferRepository.statusCheckFundTransfer(customerId);
				ChequeDeposit chequeDeposit = chequeDepositRepository.findByCustomerId(customerId);
				if ((statusCheckFundTransfer != null && statusCheckFundTransfer.getOrderStatus().name().equals(OrderStatus.SUCCESS.name()) )|| chequeDeposit != null) {
					statusTable.setFundTransfer("1");
					
					result.put("fundTransfer", "1");
				} else {
					statusTable.setFundTransfer("0");
					result.put("fundTransfer", "0");
				}
				Mip statusCheckmip = MipRepository.statusCheckmipV2(customerId);
				if(statusCheckmip == null) {
					statusTable.setMip("0");
					result.put("mip", "0");
				}else {
					Boolean mipEnable = statusCheckmip.getEnable();
					if (mipEnable) {
						statusTable.setMip("1");
						result.put("mip", "1");
					} else {
						statusTable.setMip("0");
						result.put("mip", "0");
					}
				}
				String statusCheckNominee = deatailsRepository.statusCheckNominee(customerId);
				if (statusCheckNominee != null) {
					statusTable.setNominee("1");
					result.put("nominee", "1");
				} else {
					statusTable.setNominee("0");
					result.put("nominee", "0");
				}

//				String sipStatus = sipRepository.getStatusByCustomerId(customerId);
				SipToggle sipToggle = sipToggleRepository.statusCheckSIP(customerId);
				if(sipToggle == null) {
					statusTable.setSip("0");
					result.put("sip", "0");
				}else {
					Boolean sipStatus = sipToggle.getSipEnable();
					if (sipStatus) {
						statusTable.setSip("1");
						result.put("sip", "1");
					} else {
						statusTable.setSip("0");
						result.put("sip", "0");
					}
				}
				
				String videoStatus =statusTable.getYoutube_video();
					result.put("videoStatus", videoStatus);
					
				logger.info("DB saved Result of customerId status ::::  "+result);
				logger.info("DB saved statusTable of customerId status ::::  "+statusTable);

				statusTableRepository.save(statusTable);
				return new ResponsePacket<Object>(result, MonexoConstant.statusCode.get("200"), MonexoConstant.DATA_SAVED);
				
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error( "StatusCheckService Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED_TO_SAVE);
		}
		return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("400"), MonexoConstant.PLEASE_TRY_AGAIN);
	}
}
