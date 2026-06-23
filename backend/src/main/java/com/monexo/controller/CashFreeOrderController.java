package com.monexo.controller;

import org.apache.http.util.TextUtils;
//bitbucket.atcs.com/scm/ama/monexo_lender-service.git
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.OrderDetails;
import com.monexo.request.CashFreeOrderRequest;
import com.monexo.request.CashfreeLinkRequest;
import com.monexo.response.ResponsePacket;

@RestController
public class CashFreeOrderController extends BaseController {



	private static final Logger logger = LogManager.getLogger(CashFreeOrderController.class);

	@SuppressWarnings("unchecked")
	@PostMapping(path = "/cashfreeOrderCreate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getCashFreeDetails(Authentication authentication,@RequestBody CashFreeOrderRequest request) {

		try {
			Object authObj = commonService.getAuthCustomerId(authentication, request.getCustomer_details().getCustomer_id());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			request.getCustomer_details().setCustomer_id((String)authObj);	
			logger.info("cashfreeOrderCreate Reqeust Packet :"+request);
			ResponsePacket<Object> res =cashFreeService.orderCreate(request,false,null);
			logger.info("cashfreeOrderCreate Response:"+res);
			return res;
		} catch (Exception e) {
			logger.error("getCashFreeDetails Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), e.getMessage());

		}
	}
	
	@PostMapping("/partnerClientOrderCreate")
	public ResponsePacket<Object> getCashfreeClientDetails(Authentication authentication,@RequestBody CashfreeLinkRequest request){
		try {
			
			Object authObj = commonService.getAuthCustomerId(authentication, request.getPartnerCustId());
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			String clientId = request.getCashFreeOrderRequest().getCustomer_details().getCustomer_id();
			String referById = userDetailRepository.findReferById(clientId);
			logger.info("cashfree link Reqeust Packet :"+request);
			if(!(request.getPartnerCustId().equalsIgnoreCase(referById))) {
				return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("400"), MonexoConstant.INVALID_CUSTOMER_DETAILS);
			}
			ResponsePacket<Object> res =cashFreeService.orderCreate(request.getCashFreeOrderRequest(),true,referById);
			logger.info("cashfree link Response:"+res);
			return res;
		} catch (Exception e) {
			logger.error("getCashFreeDetails Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), e.getMessage());

		}
	}

	@GetMapping("/getOrderStatusByOrderId/{orderId}")
	public ResponsePacket<OrderDetails> getOrderStatusByOrderId(@PathVariable String orderId) {
		try {
			if (TextUtils.isEmpty(orderId)) {
				return new ResponsePacket<OrderDetails>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.ORDERID_SHOULD_NOT_BE_EMPTY);
			}
			logger.info("getOrderStatusByOrderId OrderId :"+orderId);
			ResponsePacket<OrderDetails> res = cashFreeService.getOrderById(orderId);
			logger.info("getOrderStatusByOrderId response :"+res);			
			return res;

		} catch (Exception e) {
			logger.error("OrderStatus Error ::: " + e.getMessage(), e);
			return new ResponsePacket<OrderDetails>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
	@GetMapping("/getFirstFundTransfer")
	public ResponsePacket<Object> getFirstFundTransfer(@RequestParam String customerId) {
		try {
			logger.info("getFirstFundTransfer customerID :"+customerId);
			ResponsePacket<Object> response = cashFreeService.getFirstFundtransfer(customerId);
			logger.info("getFirstFundTransfer response :"+response);			
			return response;
		} catch (Exception e) {
			logger.error("getFirstFundTransfer Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
}
