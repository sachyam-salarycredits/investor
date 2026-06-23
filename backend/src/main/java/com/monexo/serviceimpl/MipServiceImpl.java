package com.monexo.serviceimpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.controller.MoEngageController;
import com.monexo.entity.Mip;
import com.monexo.entity.MipOption;
import com.monexo.entity.MipPartner;
import com.monexo.entity.UserDetails;
import com.monexo.repository.MipOptionRepository;
import com.monexo.repository.MipPartnerRepository;
import com.monexo.repository.MipRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.CommonRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.request.MipOptionRequest;
import com.monexo.request.MipRequest;
import com.monexo.request.MoActions;
import com.monexo.request.MoEngageCreateRequest;
import com.monexo.request.MoEngageEventRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.MipService;
import com.monexo.service.SalesforceService;
import com.utility.Constants;

@Service
public class MipServiceImpl implements MipService {

	

	@Autowired
	private MipPartnerRepository mipPartnerRepository;

	@Autowired
	private MipOptionRepository mipOptionRepository;

	@Autowired
	private MipRepository mipRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	SalesforceService salesforceService;

	@Autowired
	private FlyyTriggerService flyyTriggerService;
	
	@Autowired
	private MoEngageController moEngageController;

	private static final Logger logger = LogManager.getLogger(MipServiceImpl.class);

	@Override
	public List<MipOption> getMipDetails() throws Exception {
		try {
			List<MipOption> mipOptionList = mipOptionRepository.findAll();
			if (!mipOptionList.isEmpty()) {
				for (MipOption mipOption : mipOptionList) {
					if (Constants.Donate_Full_Interest.equalsIgnoreCase(mipOption.getOptionName())) {
						mipOption.setPartnerList(mipPartnerRepository.findAll());
						break;
					}

				}

			}
			return mipOptionList;
		} catch (Exception e) {
			System.out.println("Error ::: MipServiceImpl -->getMipDetails() " + e);
			logger.error("MipServiceImpl Error ::: " + e.getMessage(), e);
			throw new Exception(e.getMessage());
		}
	}

	@Override
	@Transactional
	public ResponsePacket<Object> saveMipDetails(MipRequest mipRequest) throws Exception {

		boolean b = false;
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {
			UserDetails user = userDetailRepository.findByCustomerId(mipRequest.getCustomerId());

			if (user == null) {
				logger.info("Pan Request :::: " + user);
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			}
			if (mipRequest.getMipOptionId() == null) {
				throw new Exception(MonexoConstant.MIP_OPTION_ID_SHOULD_NOT_BE_NULL);
			}
			MipOption mipOption = mipOptionRepository.getById(mipRequest.getMipOptionId());
			if (!mipOptionRepository.existsById(mipRequest.getMipOptionId())) {
				throw new Exception(MonexoConstant.INVALID_MIP_ID);
			}
//			if (mipRequest.getMipPartnerId() != null) {
//				if (!mipPartnerRepository.existsById(mipRequest.getMipPartnerId()))
//					throw new Exception(MonexoConstant.INVALID_PARTNER_ID);
//			}
			/*
			 * if (mipRequest.getMipCauseId() != null) { if
			 * (!mipCauseRepository.existsById(mipRequest.getMipCauseId())) throw new
			 * Exception(MonexoConstant.INVALID_ID);// }
			 */
			if (mipOption.getOptionName().equals(Constants.Donate_Full_Interest)) {
				if (mipRequest.getMipPartnerId() == null ) {
					throw new Exception("In " + mipOption.getOptionName()
							+ MonexoConstant.OPTION_PARTNER_AND_CAUSE_ID_SHOULD_BE_NULL);
				}
			}

			Mip mip = mipRepository.findByCustomerId(mipRequest.getCustomerId());
			logger.info("mip :::: " + mip);
			if (mip == null) {
				mip = new Mip();
				b = true;
			}
			mip.setCustomerId(mipRequest.getCustomerId());
			mip.setMipPartnerId(mipRequest.getMipPartnerId());
			mip.setMipOptionId(mipRequest.getMipOptionId());
			mip.setEnable(true);
			MipOptionRequest mipRequestfinal = new MipOptionRequest(mip.getCustomerId(), mipOption.getIntrestPercent(),mip.getMipPartnerId());
			SalesForceResponsePacket sfResponse = salesforceService.pushMip(mipRequestfinal);
			msg = sfResponse.getStatusMessage();
			code = sfResponse.getStatusCode();
			data = mip;
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
				mipRepository.save(mip);
				logger.info("Mip save in db :" + mip);
				if (b) {
					try {
						FlyyRequest flyyRequest = new FlyyRequest();
						flyyRequest.setExt_user_id(mipRequest.getCustomerId());
						flyyRequest.setEvent_key("mip_completed");
						logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
						flyyTriggerService.flyyTrigger(flyyRequest);
					} catch (Exception e) {
						logger.error("Error for Flyy event trigger " + e.getMessage(), e);
					}
				}
//				//for moEngage EVENT attribute
				try {
					Map<String, Object> map = new HashMap<String, Object>();
					map.put("mip_type", mipOption.getOptionName());
					moEngageController.convertMOEvent(MonexoConstant.MOTYPE_EVENT, mipRequest.getCustomerId(), map, MonexoConstant.MOACTION_MIP);
				}catch(Exception e) {
					logger.error("Error for convert moEngage event request " + e.getMessage() + "  " + e);
				}
				
				
//					MoEngageEventRequest moRequest = new MoEngageEventRequest();
//					Map<String, Object> map = new HashMap<String, Object>();
//					Object obj = new Object();
//					List<MoActions> acreq= new ArrayList<MoActions>();
//					MoActions ac = new MoActions();
//					try {
//						map.put("mip_type", mipOption.getOptionName());
//						String strJson = new Gson().toJson(map);
//						obj = new Gson().fromJson(strJson, obj.getClass());
//						logger.info("MOengage eventTrigger Attributes "+obj);
//						ac.setAttributes(obj);
//						ac.setAction("MIP");
//						acreq.add(ac);
//						
//						moRequest.setType("event");
//						moRequest.setCustomer_id(mipRequest.getCustomerId());
//						moRequest.setActions(acreq);
//						
//						moEngageController.moEventTrigger(moRequest);
//						logger.info("MOengage MIP eventTrigger request entered:::"+moRequest);
//					}catch (Exception e) {
//						logger.error("Error for moEngage event trigger " + e.getMessage() + "  " + e);
//					}
					
					//for moEngage USER attribute
				Map<String, Object> mapUser = new HashMap<String, Object>();
				mapUser.put("mip_status", true);
				moEngageController.convertMOCreate(MonexoConstant.MOTYPE_CUSTOMER, mipRequest.getCustomerId(), mapUser);
//					MoEngageCreateRequest mocreateRequest = new MoEngageCreateRequest();
//					Map<String, Object> mapUser = new HashMap<String, Object>();
//					Object objUser = new Object();
//					try {
//						mapUser.put("mip_status", true);
//						String strJson = new Gson().toJson(mapUser);
//						objUser = new Gson().fromJson(strJson, objUser.getClass());
//						
//						mocreateRequest.setType("customer");
//						mocreateRequest.setCustomer_id(mipRequest.getCustomerId());
//						mocreateRequest.setAttributes(objUser);
//						moEngageController.createUser(mocreateRequest);
//						logger.info("MOengage MIP_toggle USER Trigger request entered:::"+mocreateRequest);
//					}catch (Exception e) {
//						logger.error("Error for moEngage USER Trigger " + e.getMessage() + "  " + e);
//					}
				
			}
		}

		catch (Exception e) {
			logger.error("Error  " + e.getMessage(), e);
			code = "204";
			msg = MonexoConstant.FAILED_TO_SAVE;
		}
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("Response" + response);
		return response;
	}

	@Override
	public ResponsePacket<Object> mipTongleUpdate(CommonRequest mipRequest) throws Exception {

		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {
			Mip mip = mipRepository.findByCustomerId(mipRequest.getCustomerId());
			logger.info("mip :::: " + mip);
			if (mip == null) {
				mip = new Mip();
				mip.setCustomerId(mipRequest.getCustomerId());
				mip.setEnable(mipRequest.isEnable());
				mipRepository.save(mip);
			}
			mip.setEnable(mipRequest.isEnable());
			mipRequest.setMipFlag(true);
			SalesForceResponsePacket sfResponse = salesforceService.pushMipAutoInvestTongle(mipRequest);
			msg = sfResponse.getStatusMessage();
			code = sfResponse.getStatusCode();
			if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
				mipRepository.save(mip);
				data = mip;
				logger.info("mip tongle saved db :::: ");
				//for moEngage USER attribute
//				MoEngageCreateRequest mocreateRequest = new MoEngageCreateRequest();
//				Map<String, Object> mapUser = new HashMap<String, Object>();
//				Object objUser = new Object();
//				Map<String, Object> mapUser = new HashMap<String, Object>();
//				try {
//					mapUser.put("mip_status", mip.getEnable());
//					String strJson = new Gson().toJson(mapUser);
//					objUser = new Gson().fromJson(strJson, objUser.getClass());
//					
//					mocreateRequest.setType("customer");
//					mocreateRequest.setCustomer_id(mipRequest.getCustomerId());
//					mocreateRequest.setAttributes(objUser);
//					moEngageController.createUser("customer",mipRequest.getCustomerId(),mapUser);//mocreateRequest
//					logger.info("MOengage MIP_toggle USER Trigger request entered:::"+mapUser);
//				}catch (Exception e) {
//					logger.error("Error for moEngage USER trigger " + e.getMessage() + "  " + e);
//				}
				Map<String, Object> mapUser = new HashMap<String, Object>();
				mapUser.put("mip_status", mip.getEnable());
				moEngageController.convertMOCreate("customer",mipRequest.getCustomerId(),mapUser);
			} else {
				logger.info("mip tongle not saved db :::: ");
			}

		}
		catch (Exception e) {
			logger.error("Error  " + e.getMessage(), e);
			code = "204";
			msg = MonexoConstant.FAILED_TO_SAVE;
		}
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("Response" + response);
		return response;

	}

	@Override
	public ResponsePacket<Object> getMipDetail(String customerId) throws Exception {
		ResponsePacket<Object> responceData = new ResponsePacket<Object>();
		try {
			if (customerId == null) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			}

			Mip mipDetails = mipRepository.findByCustomerId(customerId);
			logger.info("MipDetails :::: " + mipDetails);

			if (mipDetails != null) {
				responceData.setStatusCode(MonexoConstant.statusCode.get("200"));
				responceData.setData(mipDetails);
				responceData.setMessage(MonexoConstant.DATA_RETRIEVED_SUCCESSFULLY);
			} else {
				responceData.setStatusCode(MonexoConstant.statusCode.get("204"));
				responceData.setMessage(MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);

			}

		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			responceData.setMessage("Error " + e.getMessage());
		}
		return responceData;

	}

	@Transactional
	@Override
	public ResponsePacket<Object> savePartnerList(List<MipPartner> partnerList) throws Exception {
		
		try {
			mipPartnerRepository.deleteAll();
			mipPartnerRepository.saveAll(partnerList);
			logger.info("savePartnerAndCause saved into DB");
			return  new ResponsePacket<Object>(null,"200","Data is successfully inserted.");
		} catch (Exception e) {
			logger.info("Failed savePartnerAndCause Error :: "+e);
			return  new ResponsePacket<Object>(null,"204","Failed to save");
		}

	}

}
