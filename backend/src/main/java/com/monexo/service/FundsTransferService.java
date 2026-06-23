//package com.monexo.service;
//
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.monexo.config.MonexoConstant;
//import com.monexo.entity.FundsTransfer;
//import com.monexo.repository.FundsTransferRepository;
//import com.monexo.request.FlyyRequest;
//import com.monexo.response.ResponseData;
//import com.monexo.response.ResponsePacket;
//
//@Service
//public class FundsTransferService {
//	private static final Logger logger = LogManager.getLogger(FundsTransferService.class);
//
//	@Autowired
//	private FundsTransferRepository fundsTransferRepository;
//	
//	@Autowired
//	private FlyyTriggerService flyyTriggerService;
//
//	public ResponseData saveFunds(FundsTransfer fundsTransfer) throws Exception {
//		// FundsTransferResponse result =
//		// fundsTransferRepository.findByCustomerId(fundsTransfer.getCustomerId());
//		ResponseData responseData = new ResponseData();
//		boolean b=false;
//		FundsTransfer result = fundsTransferRepository.findFundsTransferByCustomerId(fundsTransfer.getCustomerId());
//		if (result == null) {
//			result = new FundsTransfer();
//			b=true;
//		}
//		result.setAccountNumber(fundsTransfer.getAccountNumber());
//		result.setAmount(fundsTransfer.getAmount());
//		result.setCustomerId(fundsTransfer.getCustomerId());
//		result.setIfsc(fundsTransfer.getIfsc());
//		result.setPaymentMode(fundsTransfer.getPaymentMode());
//		result.setOrderStatus(fundsTransfer.getOrderStatus());
//		result.setOrderId(fundsTransfer.getOrderId());
//		result.setUpiId(fundsTransfer.getUpiId());
//		try {
//			logger.info("DB saved FundsTransfer :: " + responseData);
//			FundsTransfer save = fundsTransferRepository.save(result);
//			if (save != null) {
//				responseData.setData(save);
//				responseData.setMessage(MonexoConstant.DATA_SAVED);
//				responseData.setStatusCode(MonexoConstant.statusCode.get("200"));
//				
//				if (b) {
//					try {
//						FlyyRequest flyyRequest = new FlyyRequest();
//						flyyRequest.setExt_user_id(fundsTransfer.getCustomerId());
//						flyyRequest.setEvent_key("fundtransfer_completed");
//						logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
//						flyyTriggerService.flyyTrigger(flyyRequest);
//					} catch (Exception e) {
//						logger.error("Error for Flyy event trigger " + e.getMessage()+"  "+ e);
//					}
//				}
//			}
//		} catch (Exception e) {
//			responseData.setStatusCode("204");
//			responseData.setMessage("Failed to save");
//		}
//		return responseData;
//
//	}
//
//	public ResponsePacket<Object> getfundTransfer(String customerId) {
//		FundsTransfer result = fundsTransferRepository.findFundsTransferByCustomerId(customerId);
//		if (result != null) {
//			logger.info("FundsTransfer details by customerId :: " + result);
//			return new ResponsePacket<Object>(result, MonexoConstant.statusCode.get("200"),
//					MonexoConstant.GETFUNDTRANSFER);
//		}
//		return new ResponsePacket<Object>(result, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
//
//	}
//
//}
