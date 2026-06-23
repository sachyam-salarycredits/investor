
package com.monexo.service;

import java.util.List;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.AutoInvestment;
import com.monexo.entity.AutoInvestmentData;
import com.monexo.repository.AutoInvestmentDataRepository;
import com.monexo.repository.AutoInvestmentRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AppsFlyerUserRequest;
import com.monexo.request.CommonRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.request.SFAutoInvestment;
import com.monexo.response.AutoInvestmentResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;

@Service
public class AutoinvestmentService {
	@Autowired
	private AutoInvestmentRepository autoInvestmentRepository;
	
	@Autowired
	SalesforceService salesforceService;

	@Autowired
	private FlyyTriggerService flyyTriggerService;
	
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private AppsFlyerService appsFlyerService;
	
	@Autowired
	private AutoInvestmentDataRepository autoInvestmentDataRepository;

	private static final Logger logger = LogManager.getLogger(AutoinvestmentService.class);
	public ResponsePacket<Object> saveDetails(AutoInvestment autoInvestment) throws Exception {
		logger.info("AutoInvestment :::: " + autoInvestment);
		String msg = "";
		String code = "";
		Object data = null;
		boolean b = false;
		AutoInvestment persistAutoInvestment = autoInvestmentRepository
				.findAutoInvestmentByCustomerId(autoInvestment.getCustomerId());
		if (persistAutoInvestment == null) {
			persistAutoInvestment = new AutoInvestment();
			b = true;
		}
		persistAutoInvestment.setTotalAmount(autoInvestment.getTotalAmount());
		persistAutoInvestment.setConservetiveRisk(autoInvestment.getConservetiveRisk());
		persistAutoInvestment.setHighRisk(autoInvestment.getHighRisk());
		persistAutoInvestment.setModerateRisk(autoInvestment.getModerateRisk());
		persistAutoInvestment.setCustomerId(autoInvestment.getCustomerId());
		if (persistAutoInvestment != null) {
			if (persistAutoInvestment.getTotalAmount() > 0) {

				try {
					double conrisk = (persistAutoInvestment.getConservetiveRisk() / 100)
							* persistAutoInvestment.getTotalAmount();
					double modRisk = (persistAutoInvestment.getModerateRisk() / 100)
							* persistAutoInvestment.getTotalAmount();
					double autorisk = (persistAutoInvestment.getHighRisk() / 100)
							* persistAutoInvestment.getTotalAmount();
					double totalpercentage = conrisk + modRisk + autorisk;
					if (persistAutoInvestment.getTotalAmount() == totalpercentage) {
						SFAutoInvestment sfAutoInvestment = new SFAutoInvestment(persistAutoInvestment.getCustomerId(),String.valueOf(persistAutoInvestment.getTotalAmount()),String.valueOf(persistAutoInvestment.getConservetiveRisk()),String.valueOf(persistAutoInvestment.getModerateRisk()),String.valueOf(persistAutoInvestment.getHighRisk()));
						SalesForceResponsePacket sfResponse =  salesforceService.pushAutoInvest(sfAutoInvestment);
						msg = sfResponse.getStatusMessage();
						code = sfResponse.getStatusCode();
						data = persistAutoInvestment;
						if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
							autoInvestmentRepository.save(persistAutoInvestment);
							logger.info("DB saved AutoInvestment ::::  ");
							
							String os = userDetailRepository.findByCustomerId(autoInvestment.getCustomerId()).getOsType();
						
							AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
							logger.info("Appsfly AutoInvestment Request entered: ");
								appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
								appsFlyRequest.setCustomerId(autoInvestment.getCustomerId());
								appsFlyRequest.setEvent(MonexoConstant.AF_AUTOINVEST);
								appsFlyRequest.setRevenue(String.valueOf(autoInvestment.getTotalAmount()));
							logger.info("Appsfly AutoInvestment exited: ");
								appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
							logger.info("Appsfly AutoInvestment Request: {}",appsFlyRequest);
							
							if (b) {
								try {
									FlyyRequest flyyRequest = new FlyyRequest();
									flyyRequest.setExt_user_id(autoInvestment.getCustomerId());
									flyyRequest.setEvent_key("autoinvest_completed");
									logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
									flyyTriggerService.flyyTrigger(flyyRequest);
								} catch (Exception e) {
									logger.error("Error for Flyy event trigger " + e.getMessage(), e);
								}
							}

						} else {
							logger.info("Failed to db Saved AutoInvestment ::::  ");
						}
					} else {
						msg = MonexoConstant.PLEASE_ENTER_PROPER_AMOUNT;
						code = MonexoConstant.statusCode.get("400");
					}
				} catch (Exception e) {
					logger.error("AutoinvestmentService Error ::: " + e.getMessage(), e);
				}
			} else {
				msg = MonexoConstant.PLEASE_ENTER_PROPER_AMOUNT;
				code = MonexoConstant.statusCode.get("400");
			}
		}
		
		ResponsePacket<Object> response = new ResponsePacket<Object>(data,code,msg);
		logger.info("Response" + response);
		return response;
	}
	
	public ResponsePacket<Object> tongleAutoUpdate(CommonRequest commonRequest) throws Exception {

		logger.info("reqeust :::: " + commonRequest);
		
		String msg = "";
		String code = "";
		Object data = null;
		AutoInvestment persistAutoInvestment = autoInvestmentRepository
				.findAutoInvestmentByCustomerId(commonRequest.getCustomerId());
		
		
		if (persistAutoInvestment == null) {
			persistAutoInvestment = new AutoInvestment();
			persistAutoInvestment.setCustomerId(commonRequest.getCustomerId());
			persistAutoInvestment.setEnable(commonRequest.isEnable());
			autoInvestmentRepository.save(persistAutoInvestment);
		}
		commonRequest.setEnable(commonRequest.isEnable());
		SalesForceResponsePacket sfResponse = salesforceService.pushMipAutoInvestTongle(commonRequest);
		msg = sfResponse.getStatusMessage();
		code = sfResponse.getStatusCode();
		if(!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
			persistAutoInvestment.setEnable(commonRequest.isEnable());
			autoInvestmentRepository.save(persistAutoInvestment);
			data = persistAutoInvestment;
			logger.info("DB Update  ::::  ");
		}else {
			logger.info("Failed to db Saved AutoInvestment ::::  ");			
		}
		ResponsePacket<Object> responceData =new ResponsePacket<Object>(data,code,msg);
		logger.info("Respnse ::::  "+responceData);			
		
		return responceData;
	}

	public ResponsePacket<Object> getAutoInvestmentdetails(String customerId) {
		AutoInvestment autoInvestment = autoInvestmentRepository.findAutoInvestmentByCustomerId(customerId);
		ResponsePacket<Object> responceData = new ResponsePacket<Object>();
		logger.info("AutoInvestment :: " + autoInvestment);
/*        we don`t need here AutoInvestmentResponse , need to replace by AutoInvestment */
		
		if (autoInvestment != null) {
			List<AutoInvestmentData> autoInvestmentData = autoInvestmentDataRepository.findAll();
			String flag = "Custom";
			for(AutoInvestmentData autoInvestmentdata : autoInvestmentData) {
				Double ConservativeRisk = Double.valueOf(autoInvestmentdata.getConservativeRisk());
				Double ModerateRisk = Double.valueOf(autoInvestmentdata.getModerateRisk());
				Double HighRisk = Double.valueOf(autoInvestmentdata.getHighRisk());
				if(ConservativeRisk.equals(autoInvestment.getConservetiveRisk()) && ModerateRisk.equals(autoInvestment.getModerateRisk()) && HighRisk.equals(autoInvestment.getHighRisk()) && !autoInvestmentdata.getCategoryType().equalsIgnoreCase("First Time")) {
					flag = autoInvestmentdata.getCategoryType();
				}
			}
			
			AutoInvestmentResponse autoResponse = new  AutoInvestmentResponse(autoInvestment.getTotalAmount(),autoInvestment.getConservetiveRisk(),autoInvestment.getModerateRisk(),autoInvestment.getHighRisk(),autoInvestment.getEnable(),flag);
			responceData.setStatusCode(MonexoConstant.statusCode.get("200"));
			responceData.setData(autoResponse);
			responceData.setMessage(MonexoConstant.DATA_RETRIEVED_SUCCESSFULLY);
		} else {
			responceData.setStatusCode(MonexoConstant.statusCode.get("204"));
			responceData.setMessage(MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);
		}
		return responceData;
	}
	
	public ResponsePacket<Object> getAutoinvestDate() {
		
		ResponsePacket<Object> responceData = new ResponsePacket<>();
		
		List<AutoInvestmentData> autoInvestmentData = autoInvestmentDataRepository.findAll();
		
		responceData.setStatusCode(MonexoConstant.statusCode.get("200"));
		responceData.setData(autoInvestmentData);
		
		return responceData;
	}

}
