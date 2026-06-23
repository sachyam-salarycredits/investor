package com.monexo.controller;


import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.entity.UpiStorageMandateData;
import com.monexo.entity.sip.Sip;
import com.monexo.request.SipToggleReq;
import com.monexo.request.sip.SipReqeust;
import com.monexo.request.sip.UpiReqeust;
import com.monexo.response.ResponsePacket;
import com.monexo.serviceimpl.JWTAccessTokenResp;

@RestController
public class SipController extends BaseController{

	

	private static final Logger logger = LogManager.getLogger(SipController.class);


	
	@PostMapping(path = "/createSip", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?>  createSip(Authentication authentication,@RequestBody SipReqeust sipRequest) {
		try {

			Object authObj = commonService.getAuthCustomerId(authentication, sipRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>(authObj,HttpStatus.OK);
			}
			sipRequest.setCustomerId((String)authObj);

			logger.info("createSip request Packet :::: "+sipRequest);

			if(null == userDetailRepository.findByCustomerId(sipRequest.getCustomerId())) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			}else {
				String msg = "";
				Sip sip = sipService.createLotasPay(sipRequest);
				if(sip!=null) {
					sip = sipService.saveSip(sip, sipRequest.getCustomerId(),false);
					msg = "Sip insert successfully.";
				}
				logger.info("createSip Response :::: "+sip);

				
				return new ResponseEntity<>(new ResponsePacket<Object>(sip,MonexoConstant.statusCode.get("200"),msg),HttpStatus.OK);
			}

		}catch(Exception e) {
			logger.error( "createSip Error ::: "+e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false,MonexoConstant.statusCode.get("400"),e.getMessage()),HttpStatus.OK);
		}
	}

	@PostMapping(path = "/v2/createSip", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?>  createSipV2(Authentication authentication,@RequestBody SipReqeust sipRequest) {
		try {

			Object authObj = commonService.getAuthCustomerId(authentication, sipRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>(authObj,HttpStatus.OK);
			}
			sipRequest.setCustomerId((String)authObj);

			logger.info("createSip request Packet :::: "+sipRequest);

			if(null == userDetailRepository.findByCustomerId(sipRequest.getCustomerId())) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			}else {
				String msg = "";
				Sip sip = sipService.createLotasPayV2(sipRequest);
				if(sip!=null) {
					sip = sipService.saveSipV2(sip, sipRequest.getCustomerId(),false);
					msg = "Sip insert successfully.";
				}
				logger.info("createSip Response :::: "+sip);

				
				return new ResponseEntity<>(new ResponsePacket<Object>(sip,MonexoConstant.statusCode.get("200"),msg),HttpStatus.OK);
			}

		}catch(Exception e) {
			logger.error( "createSip Error ::: "+e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false,MonexoConstant.statusCode.get("400"),e.getMessage()),HttpStatus.OK);
		}
	}
	
	@PostMapping(path = "/getSipDetailsByCustomerIdAndSourceId", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?>  getSipDetailsByCustomerIdAndSourceId(Authentication authentication,@RequestBody  SipReqeust sipRequest) {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, sipRequest.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>(authObj,HttpStatus.OK);
			}
			sipRequest.setCustomerId((String)authObj);
			logger.info("getSipDetailsByCustomerIdAndSourceId request Packet :::: "+sipRequest);

			if(null == userDetailRepository.findByCustomerId(sipRequest.getCustomerId())) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			}else {
				String msg = "Sip details.";
				Sip sip = sipService.getSipDetailsByCustomerIdAndSourceId(sipRequest);
				logger.info("getSipDetailsByCustomerIdAndSourceId response :::: "+sip);
				return new ResponseEntity<>(new ResponsePacket<Object>(sip,MonexoConstant.statusCode.get("200"),msg),HttpStatus.OK);
			}

		}catch(Exception e) {
			System.out.println("Error ::: SipController -->getSipDetailsByCustomerIdAndSourceId() "+e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false,MonexoConstant.statusCode.get("400"),e.getMessage()),HttpStatus.OK);
		}
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/getSipDetails")
	public ResponsePacket<Object> getSipdetails(Authentication authentication,@RequestParam String customerId) throws Exception {
		Object authObj = commonService.getAuthCustomerId(authentication, customerId);
		if(authObj instanceof  ResponsePacket) {
			return (ResponsePacket<Object>)authObj;
		}
		logger.info("getSipDetails Request ::: Customer Id"+customerId+"");
		customerId = (String)authObj;
		ResponsePacket<Object> getSipData = sipService.GetSipData(customerId);
		logger.info("getSipDetails Response ::: "+getSipData);
		return getSipData;

	}

	
	@PostMapping("/saveSipDataFromLotasPay")
	public ResponsePacket<Object> saveSIP(@RequestBody String request) throws Exception {

		try {
			Sip sip  = new Gson().fromJson(request,Sip.class);
			return new ResponsePacket<Object>(sipService.saveSip(sip, sip.getNach_debit().getReference1(),true),"200","Sucessfully Saved");
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponsePacket<Object>(null,"204",e.getLocalizedMessage());
		}
	}

	@GetMapping("/bankDetailByCid")
	public  ResponsePacket<Object> getBankDetailsByCid(@RequestParam("cid") String customerId) {
		return sipService.getBankDetailsByCid(customerId);
	}
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/sipTongle", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> sipTongle(Authentication authentication,@RequestBody SipToggleReq sipToggleReq) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, sipToggleReq.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>((ResponsePacket<Object>)authObj, HttpStatus.OK);
			}
			sipToggleReq.setCustomerId((String)authObj);
			logger.info("sipTongle request Packet : {}",sipToggleReq);
			Object response = sipService.sipToggleUpdate(sipToggleReq);
			logger.info("sipTongle response: {}",response);
			return new ResponseEntity<>(response, HttpStatus.OK);
		} catch (Exception e) {
			logger.error( "sipTongle Error :: {} Error {} ::: ",e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("400"), e.getMessage()), HttpStatus.OK);
		}
	}
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/v2/sipToggle", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> sipTongleV2(Authentication authentication,@RequestBody SipToggleReq sipToggleReq) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, sipToggleReq.getCustomerId());
			if(authObj instanceof  ResponsePacket) {
				return new ResponseEntity<>((ResponsePacket<Object>)authObj, HttpStatus.OK);
			}
			sipToggleReq.setCustomerId((String)authObj);
			logger.info("sipTongle request Packet : {}",sipToggleReq);
			Object response = sipService.sipToggleUpdateV2(sipToggleReq);
			logger.info("sipTongle response: {}",response);
			return new ResponseEntity<>(response, HttpStatus.OK);
		} catch (Exception e) {
			logger.error( "sipTongle Error :: {} Error {} ::: ",e.getMessage(),e);
			return new ResponseEntity<>(new ResponsePacket<Object>(false, MonexoConstant.statusCode.get("400"), e.getMessage()), HttpStatus.OK);
		}
	}
	
	@PostMapping(path = "/getAuthTwoToken")
	public ResponseEntity<?> getAuthTwoToken() {
		JWTAccessTokenResp accessToken = null;
		logger.info("generateToken response: " + accessToken.getAccess_token());
		return new ResponseEntity<>(null, HttpStatus.OK);
	}

	@PostMapping(path = "/validateMandate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> validateMandate(@RequestBody UpiReqeust sipRequest) {
		try {
			logger.info("validate Mandate request ::::{} ", sipRequest);
			ResponsePacket<Object> res = sipService.validateMandate(sipRequest);
			return res;
		} catch (Exception e) {
			logger.error("validate Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, "",MonexoConstant.FAILED);
		}
	}

	@PostMapping(path = "/createMandate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> createMandate(@RequestBody UpiReqeust sipRequest) {
		try {
			logger.info("createMandate Mandate request ::::{} ", sipRequest);
			ResponsePacket<Object> res = sipService.createMandate(sipRequest);
			return res;
		} catch (Exception e) {
			logger.error("createMandate Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}

	@PostMapping(path = "/executeMandate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> executeMandate(@RequestBody UpiStorageMandateData sipRequest) {
		try {
			logger.info("executeMandate Mandate request ::::{} ", sipRequest);
			sipService.executeMandate(sipRequest);
			return null;
		} catch (Exception e) {
			logger.error("executeMandate Error ::: " + e.getMessage(), e);
			return new ResponseEntity<>(null, HttpStatus.OK);
		}
	}

	@PostMapping(path = "/checkMandateStatus", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> checkStatus(@RequestBody UpiReqeust sipRequest) {
		try {
			logger.info("checkMandateStatus  request ::::{} ", sipRequest);
			sipService.checkMandateStatus(sipRequest);
			return null;
		} catch (Exception e) {
			logger.error("checkMandateStatus Error ::: " + e.getMessage(), e);
			return new ResponseEntity<>(null, HttpStatus.OK);
		}
	}

	@PostMapping(path = "/cancelSipWithToggle", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> cancelSipWithToggle(@RequestBody UpiReqeust sipRequest) {
		try {
			logger.info("cancelSipWithToggle  request ::::{} ", sipRequest);
			sipService.cancelSipWithToggle(sipRequest);
			return null;
		} catch (Exception e) {
			logger.error("cancelSipWithToggle Error ::: " + e.getMessage(), e);
			return new ResponseEntity<>(null, HttpStatus.OK);
		}
	}

	@PostMapping(path = "/predebitNotification", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> predebitNotification(@RequestBody UpiStorageMandateData sipRequest) {
		try {
			logger.info("predebitNotification  request ::::{} ", sipRequest);
			sipService.predebitNotification(sipRequest);
			return null;
		} catch (Exception e) {
			logger.error("predebitNotification Error  ::: " + e.getMessage(), e);
			return new ResponseEntity<>(null, HttpStatus.OK);
		}
	}
	
	
	@PostMapping(path = "/getNameMatch", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Boolean getNameMatcher(@RequestBody UpiReqeust sipRequest) {		
	    double distance = StringUtils.getJaroWinklerDistance(sipRequest.getFirstName(),sipRequest.getSecondName());
	    System.out.println("distance :: ->"+ distance);
	    return distance>=0.75?true:false;
	}
	
	
	
	
}
