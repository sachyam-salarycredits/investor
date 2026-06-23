package com.monexo.controller;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.dto.FlyyReferRequestDTO;
import com.monexo.dto.cashfreewebhook.resp.CashfreeWebhookresponse;
import com.monexo.dto.cashfreewebhook.resp.ErrorDetails;
import com.monexo.dto.cm.resp.RespCreateMandate;
import com.monexo.dto.upi.callback.Response;
import com.monexo.dto.upi.callback.ResponseCallBack;
import com.monexo.enm.OrderStatus;
import com.monexo.enm.PaymentTableName;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.FundsTransfer;
import com.monexo.entity.Mip;
import com.monexo.entity.OrderDetails;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.entity.UpiStorageMandateData;
import com.monexo.entity.UserDetails;
import com.monexo.entity.Webhook;
import com.monexo.entity.sip.Sip;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.FundsTransferRepository;
import com.monexo.repository.MipRepository;
import com.monexo.repository.OrderDetailsRepository;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.UpiStorageMandateDataRepo;
import com.monexo.repository.UserDetailRepository;
import com.monexo.repository.WebhookRepository;
import com.monexo.request.AppsFlyerUserRequest;
import com.monexo.request.CommonRequest;
import com.monexo.request.FlyyRequest;
import com.monexo.request.MipRequest;
import com.monexo.request.MoActions;
import com.monexo.request.MoEngageCreateRequest;
import com.monexo.request.MoEngageEventRequest;
import com.monexo.request.WebHookPayloadLotasPay;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SipWebHookResponse;
import com.monexo.service.AppsFlyerService;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.SalesforceService;
import com.monexo.serviceimpl.CommonService;
import com.monexo.serviceimpl.CommonUPI;
import com.monexo.serviceimpl.MipServiceImpl;
import com.monexo.serviceimpl.SalesForceStatusRespectToTableService;
import com.monexo.serviceimpl.SchedularService;
import com.monexo.serviceimpl.SipServiceImpl;
import com.utility.HeaderComponent;

@RestController
public class WebHookController {

	@Value("${sip.basic-auth.username.web-hook-key}")
	private String webHookKey;
	@Autowired
	WebhookRepository webhookRepository;

	@Autowired
	FundsTransferRepository fundsTransferRepository;

	@Autowired
	UserDetailRepository userDetailRepository;

	@Autowired
	BankDetailsSaveRepository bankDetailsSaveRepository;

	@Autowired
	OrderDetailsRepository orderDetailsRepository;
	@Autowired
	SalesForceStatusRespectToTableService salesForceStatusRespectToService;

	@Autowired
	SalesForceStatusRespectToTableRepository salesForceStatusRespectToTableRepository;

	@Autowired
	private FlyyTriggerService flyyTriggerService;
	@Autowired
	private SipRepository sipRepository;

	@Autowired
	private SipServiceImpl sipService;
	
	@Autowired
	RestTemplate restTemplate;

	@Autowired
	HeaderComponent headerComponent;
	
	@Value("${salesforce.apiurl.partnerReferUpdateUrl}")
	private String partnerReferUpdateUrl;
	
	@Autowired
	SalesforceService salesforceService;
	private static final Logger logger = LogManager.getLogger(WebHookController.class);
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private AppsFlyerService appsFlyerService;
	
	@Autowired
	private SchedularService schedularService;
	
	@Autowired
	private CommonUPI commonUPI;
	
	@Autowired
	MoEngageController moEngageController;
	
	@Autowired
	private UpiStorageMandateDataRepo upiStorageMandateDataRepo;
	
	@Autowired
	private SipServiceImpl sipServiceImpl;
	
	@Autowired
	private MipRepository miprepo;
	
	@Autowired
	private MipServiceImpl mipServiceImpl;
	
	public String getSalesForceToken() {
		return commonService.getSalesfToken();
	}

	@PostMapping(value = { "/webhookendpoint3", "/cash-free-payment-getway-envet" })
	public ResponsePacket<Object> stripeWebhookEndpoint3(@RequestBody String request) {

		try {
			logger.info("CashFree Webhook info :::::::" + request);
			if (!TextUtils.isEmpty(request)) {
				String orderId = StringUtils.substringBetween(request, "orderId=", "&orderAmount");
				String status = StringUtils.substringBetween(request, "txStatus=", "&paymentMode");
				String paymentMode = StringUtils.substringBetween(request, "paymentMode=", "&txMsg");
				String paymentId = null;
				try {
					paymentId = StringUtils.substringBetween(request, "referenceId=", "&txStatus");
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}

				String msg = "";
				try {
					msg = StringUtils.substringBetween(request, "txMsg=", "&txTime=");
					if (msg != null) {
						msg = msg.replace("+", " ");
						if(msg.contains("%3A")){
							msg = msg.replace("%3A", "");
						}
						if(msg.contains("00")){
							msg = msg.replace("00", "");
						}
						if(msg.contains("43")){
							msg = msg.replace("43", "");
						}
						if(msg.contains("U69")){
							msg = msg.replace("U69", "");
						}
						if(msg.contains("30")){
							msg = msg.replace("30", "");
						}
						if(msg.contains("K1")){
							msg = msg.replace("K1", "");
						}
						
					}
				} catch (Exception e) {
					logger.error("Msg Error : " + e.getLocalizedMessage());
				}
				logger.info("Order Id= " + orderId + "  Order Status = " + status + "   " + "paymentMode = "
						+ paymentMode + "  msg =" + msg);
				if(orderId==null) {
					logger.error("cashfree webhook Order id is null : ");
					return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
				}

				OrderDetails order = orderDetailsRepository.findByOrderId(orderId);
				if (order != null) {
					
					/*
					 * We have observed that web hook hit 2 time on same orderId and payment id so we
					 * will store only one time in our db
					 */
					
					/* start */
					if(order.getOrderStatus() !=null && order.getOrderStatus().name().equals(OrderStatus.SUCCESS.name())) {
						logger.info("Payement Already done respect to Order Id");
						return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), "Payment Already Done");
					}
					/* end */
					
					
					if (status.contains(OrderStatus.FAILED.name())) {
						order.setOrderStatus(OrderStatus.FAILED);
					} else if (status.contains(OrderStatus.SUCCESS.name())) {

						FundsTransfer fundsTransfer = fundsTransferRepository
								.findFundsTransferByCustomerId(order.getCustomerId());
						if (fundsTransfer == null)
							fundsTransfer = new FundsTransfer();
						BankDetailsSave bank = bankDetailsSaveRepository.findByCustomerId(order.getCustomerId());
						fundsTransfer.setAccountNumber(bank.getAccountNumber());
                        fundsTransfer.setIfsc(bank.getIfscCode());
						fundsTransfer.setOrderStatus(OrderStatus.SUCCESS);
						fundsTransfer.setCustomerId(order.getCustomerId());
						fundsTransfer.setPaymentMode(paymentMode);
						fundsTransfer.setOrderId(orderId);
						fundsTransfer.setAmount(order.getOrderAmount());
						fundsTransfer.setIp(order.getIp());
						fundsTransfer.setPaymentId(paymentId);
						if (paymentMode.equals("NET_BANKING")) {
							fundsTransfer.setAmount(order.getOrderAmount() - MonexoConstant.NET_BANKING_AMT);
						}

						SalesForceStatusRespectToTable salesForceStatusRespectToTable = salesForceStatusRespectToTableRepository
								.getByCustomerIdAndTableName(order.getCustomerId(),
										PaymentTableName.CASHFREE_FUNDTRANSFER.name());
						if (salesForceStatusRespectToTable == null) {
							salesForceStatusRespectToTable = new SalesForceStatusRespectToTable();
						}
						salesForceStatusRespectToTable.setCustomerId(order.getCustomerId());
						salesForceStatusRespectToTable.setPamymentTable(PaymentTableName.CASHFREE_FUNDTRANSFER.name());
						salesForceStatusRespectToTable.setPushMsg(OrderStatus.PENDING);
						salesForceStatusRespectToTable.setSalesforcePush(false);
						fundsTransfer.setSalesForceStatusRespectToTable(salesForceStatusRespectToTable);
						fundsTransferRepository.save(fundsTransfer);
						
						schedularService.cashFreeFundTransferSchedular();
						
						List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(order.getCustomerId());
						String flyy_event;
					
						try {
							if(orders!=null && orders.size() != 0) {
								flyy_event = "fundtransfer_completed";
							}else {
								flyy_event = "first_fundtransfer";
							}
								//for Flyy
								FlyyRequest flyyRequest = new FlyyRequest();
								logger.info("Flyy Request entered: ");
								flyyRequest.setExt_user_id(fundsTransfer.getCustomerId());
								flyyRequest.setEvent_key(flyy_event);
								flyyRequest.setEvent_data(" { \"amount\" : "+ order.getOrderAmount() + "}");
								logger.info("Flyy Request exited: ");
								logger.info("Event Trigger for Flyy data: " + flyyRequest);
								flyyTriggerService.flyyTrigger(flyyRequest);
							
							}catch (Exception e) {
								logger.error("Error for Flyy event trigger " + e.getMessage() + "  " + e);
							}
						
							//for AppsFly
							if(orders!=null && orders.size() != 0) {
								logger.info("Userid is already done first fund transfer {}",order.getCustomerId());
							}else {
								String os = userDetailRepository.findByCustomerId(order.getCustomerId()).getOsType();
								
								AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
								logger.info("Appsfly cashfree fundtrasfer Request entered: ");
								appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
								appsFlyRequest.setCustomerId(order.getCustomerId());
								appsFlyRequest.setEvent(MonexoConstant.AF_FUNDTRANSFER);
								appsFlyRequest.setRevenue(order.getOrderAmount().toString());
								logger.info("Appsfly cashfree fundtrasfer exited: ");
								appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
								logger.info("Appsfly cashfree fundtrasfer Request: {}",appsFlyRequest);	
							}
							order.setOrderStatus(OrderStatus.SUCCESS);
					} else if (status.contains(OrderStatus.USER_DROPPED.name())) {
						order.setOrderStatus(OrderStatus.USER_DROPPED);
					} else {
						order.setOrderStatus(OrderStatus.ACTIVE);
					}
					order.setTxMsg(msg);
					order.setPaymentMode(paymentMode);
					orderDetailsRepository.save(order);
				} else {
					Webhook we = webhookRepository.findByOrderId(orderId);
					if (we == null) {
						we = new Webhook();
						we.setOrderId(orderId);
					}
					we.setStatus(status);
					we.setPaymentMode(paymentMode);
					webhookRepository.save(we);
				}
				logger.info("Webhook Order Status saved");
			}
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("cash-free-payment-getway-envet Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	@PostMapping(value = { "v2/webhookendpoint3", "v2/cash-free-payment-getway-envet" })
	public ResponsePacket<Object> stripeWebhookEndpoint(@RequestBody String request) {

		try {
			logger.info("CashFree Webhook info :::::::" + request);
			if (!TextUtils.isEmpty(request)) {
				CashfreeWebhookresponse response = new Gson().fromJson(request, CashfreeWebhookresponse.class);
				logger.info(response);
				String orderId = response.getData().getOrder().getOrder_id();
				String status = response.getData().getPayment().getPayment_status();
//				String status = response.getData().getPayment().getPayment_status();)
				String paymentMode = response.getData().getPayment().getPayment_group();
				String paymentId = response.getData().getPayment().getCf_payment_id();
				
				String upi_id = "";
				if(response.getData().getPayment().getPayment_method().getUpi() != null) {
					upi_id = response.getData().getPayment().getPayment_method().getUpi().getUpi_id();
				}

				String msg = "";
				try {
					msg = response.getData().getPayment().getPayment_message();
					if (msg != null) {
						msg = msg.replace("+", " ");
						if(msg.contains("%3A")){
							msg = msg.replace("%3A", "");
						}
						if(msg.contains("00")){
							msg = msg.replace("00", "");
						}
						if(msg.contains("43")){
							msg = msg.replace("43", "");
						}
						if(msg.contains("U69")){
							msg = msg.replace("U69", "");
						}
						if(msg.contains("30")){
							msg = msg.replace("30", "");
						}
						if(msg.contains("K1")){
							msg = msg.replace("K1", "");
						}
						
					}
				} catch (Exception e) {
					logger.error("Msg Error : " + e.getLocalizedMessage());
				}
				logger.info("Order Id= " + orderId + "  Order Status = " + status + "   " + "paymentMode = "
						+ paymentMode + "  msg =" + msg);
				if(orderId==null) {
					logger.error("cashfree webhook Order id is null : ");
					return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
				}
//
				OrderDetails order = orderDetailsRepository.findByOrderId(orderId);
				if (order != null) {
					
					/*
					 * We have observed that web hook hit 2 time on same orderId and payment id so we
					 * will store only one time in our db
					 */
					
					/* start */
					if(order.getOrderStatus() !=null && order.getOrderStatus().name().equals(OrderStatus.SUCCESS.name())) {
						logger.info("Payement Already done respect to Order Id");
						return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), "Payment Already Done");
					}
					/* end */
					
					//before saving order status check bank data same as registered
					BankDetailsSave bank = bankDetailsSaveRepository.findByCustomerId(order.getCustomerId());
					UserDetails user = userDetailRepository.findByCustomerId(order.getCustomerId());
					String bankAc =""; 
					
//					if(response.getData().getOrder().getOrder_tags() != null){
//						bankAc = response.getData().getOrder().getOrder_tags().getCustomer_bank_account_number();
//						if(!(bank.getAccountNumber().equals(bankAc)) ) {
//							status=OrderStatus.FAILED.toString();
//							
//							msg ="Dear "+user.getFullName()+", your transaction made with "+bankAc+" does not match the registered bank account with us. Please try FundTransfer with your registered bank account. If the amount is debited, it will be refunded within 72 hours.";
//							order.setTxMsg(msg);
//						}
//					}
						
					if (status.contains(OrderStatus.FAILED.name())) {
						ErrorDetails ed = response.getData().getError_details();
						
						order.setOrderStatus(OrderStatus.FAILED);
						order.setErrorCode(ed.getError_code());
						order.setErrorSource(ed.getError_source());
						order.setErrorReason(ed.getError_reason());
						order.setErrorDescription(ed.getError_description());
						
					} else if (status.contains(OrderStatus.SUCCESS.name())) {

						FundsTransfer fundsTransfer = fundsTransferRepository
								.findFundsTransferByCustomerId(order.getCustomerId());
						if (fundsTransfer == null)
							fundsTransfer = new FundsTransfer();
						
						
						fundsTransfer.setAccountNumber(bank.getAccountNumber());
                        fundsTransfer.setIfsc(bank.getIfscCode());
						fundsTransfer.setOrderStatus(OrderStatus.SUCCESS);
						fundsTransfer.setCustomerId(order.getCustomerId());
						fundsTransfer.setPaymentMode(paymentMode);
						fundsTransfer.setOrderId(orderId);
						fundsTransfer.setAmount(order.getOrderAmount());
						fundsTransfer.setIp(order.getIp());
						fundsTransfer.setPaymentId(paymentId);
						if (paymentMode.equals("NET_BANKING")) {
							fundsTransfer.setAmount(order.getOrderAmount() - MonexoConstant.NET_BANKING_AMT);
						}

						SalesForceStatusRespectToTable salesForceStatusRespectToTable = salesForceStatusRespectToTableRepository
								.getByCustomerIdAndTableName(order.getCustomerId(),
										PaymentTableName.CASHFREE_FUNDTRANSFER.name());
						if (salesForceStatusRespectToTable == null) {
							salesForceStatusRespectToTable = new SalesForceStatusRespectToTable();
						}
						salesForceStatusRespectToTable.setCustomerId(order.getCustomerId());
						salesForceStatusRespectToTable.setPamymentTable(PaymentTableName.CASHFREE_FUNDTRANSFER.name());
						salesForceStatusRespectToTable.setPushMsg(OrderStatus.PENDING);
						salesForceStatusRespectToTable.setSalesforcePush(false);
						fundsTransfer.setSalesForceStatusRespectToTable(salesForceStatusRespectToTable);
						fundsTransferRepository.save(fundsTransfer);
						
						//save UPI id in bankdetails table
						bank.setUpiId(upi_id);
						bankDetailsSaveRepository.save(bank);
						logger.info("upi id saved in bankdetails table");
						schedularService.cashFreeFundTransferSchedular();
						
						Mip mipData = miprepo.findByCustomerId(order.getCustomerId());
						logger.info("save funtransefer:::mip Data:::::"+mipData);
						if(mipData == null) {
							MipRequest mipRequest = new MipRequest();
							mipRequest.setCustomerId(order.getCustomerId());
							mipRequest.setMipOptionId(4);
							mipServiceImpl.saveMipDetails(mipRequest);
							logger.info("mipData saved in DB after FT");
						}
						
						List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(order.getCustomerId());
						String flyy_event;
						try {
							if(orders!=null && orders.size() != 0) {
								flyy_event = "fundtransfer_completed";
							}else {
								flyy_event = "first_fundtransfer";
							}
								//for Flyy
								FlyyRequest flyyRequest = new FlyyRequest();
								logger.info("Flyy Request entered: ");
								flyyRequest.setExt_user_id(fundsTransfer.getCustomerId());
								flyyRequest.setEvent_key(flyy_event);
								flyyRequest.setEvent_data(" { \"amount\" : "+ order.getOrderAmount() + "}");
								logger.info("Flyy Request exited: ");
								logger.info("Event Trigger for Flyy data: " + flyyRequest);
								flyyTriggerService.flyyTrigger(flyyRequest);
							
							}catch (Exception e) {
								logger.error("Error for Flyy event trigger " + e.getMessage() + "  " + e);
							}
						
							//for AppsFly
							if(orders!=null && orders.size() != 0) {
								logger.info("Userid is already done first fund transfer {}",order.getCustomerId());
							}else {
								String os = userDetailRepository.findByCustomerId(order.getCustomerId()).getOsType();
								
								AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
								logger.info("Appsfly cashfree fundtrasfer Request entered: ");
								appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
								appsFlyRequest.setCustomerId(order.getCustomerId());
								appsFlyRequest.setEvent(MonexoConstant.AF_FUNDTRANSFER);
								appsFlyRequest.setRevenue(order.getOrderAmount().toString());
								logger.info("Appsfly cashfree fundtrasfer exited: ");
								appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
								logger.info("Appsfly cashfree fundtrasfer Request: {}",appsFlyRequest);	
							}
							
							//for moEngage EVENT trigger
							Map<String, Object> map = new HashMap<String, Object>();
							try {
								map.put("amount", order.getOrderAmount());
								map.put("paymentMethod", order.getPaymentMode());
								if(orders!=null && orders.size() != 0) {
									map.put("first_fund_transfer", false);
								}else {
									map.put("first_fund_transfer", true);
								}
								moEngageController.convertMOEvent(MonexoConstant.MOTYPE_EVENT, order.getCustomerId(), map,MonexoConstant.MOACTION_FUNDTRANSFER);

							}catch (Exception e) {
								logger.error("Error for moEngage event trigger " + e.getMessage() + "  " + e);
							}			
							order.setOrderStatus(OrderStatus.SUCCESS);
					} else if (status.contains(OrderStatus.USER_DROPPED.name())) {
						order.setOrderStatus(OrderStatus.USER_DROPPED);
					} else {
						order.setOrderStatus(OrderStatus.ACTIVE);
					}
					order.setTxMsg(msg);
					order.setPaymentMode(paymentMode);
					order.setUpiId(upi_id);
					orderDetailsRepository.save(order);
					
					///moEngage user Attribute
					if (status.contains(OrderStatus.SUCCESS.name())) {
						Map<String, Object> mapUser = new HashMap<String, Object>();
						try {
							List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(order.getCustomerId());
							double totalFunds = 0;
							for(OrderDetails od:orders) {
								totalFunds += od.getOrderAmount();
							}
							mapUser.put("total_fund_transfer", totalFunds);
							mapUser.put("no_of_deposits", orders.size());
							moEngageController.convertMOCreate(MonexoConstant.MOTYPE_CUSTOMER, order.getCustomerId(), mapUser);
						}catch (Exception e) {
							logger.error("Error for moEngage userAttribute " + e.getMessage() + "  " + e);
						}
					}
//					MoEngageCreateRequest mocreatereq = new MoEngageCreateRequest();
//					Object objUser = new Object();
//					Map<String, Object> mapUser = new HashMap<String, Object>();
//					List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(order.getCustomerId());
//					try {
//						double totalFunds = 0;
//						for(OrderDetails od:orders) {
//							totalFunds += od.getOrderAmount();
//						}
//						mapUser.put("total_fund_transfer", totalFunds);
//						mapUser.put("no_of_deposits", orders.size());
//						
//						String strJson = new Gson().toJson(mapUser);
//						objUser = new Gson().fromJson(strJson, objUser.getClass());
//						logger.info("MOengage FundTransfer user_attribute::::: "+objUser);
//						
//						mocreatereq.setType("customer");
//						mocreatereq.setCustomer_id(order.getCustomerId());
//						mocreatereq.setAttributes(objUser);
//						
//						moEngageController.createUser(mocreatereq);
//						logger.info("MOEngage fundtransfer userAttribute request:::"+mocreatereq);
					
				} else {
					Webhook we = webhookRepository.findByOrderId(orderId);
					if (we == null) {
						we = new Webhook();
						we.setOrderId(orderId);
					}
					we.setStatus(status);
					we.setPaymentMode(paymentMode);
					webhookRepository.save(we);
				}
				logger.info("Webhook Order Status saved");
			}
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("cash-free-payment-getway-envet Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	@PostMapping(value = { "/lotas-pay-payment-getway-envet-test", "/lotas-pay-payment-getway-envet" })
	public ResponsePacket<Object> lotasPay(@RequestBody String request) {
		try {
			
			logger.info("Sip WH String Request :::::::" + request);
			WebHookPayloadLotasPay lotasPay = new Gson().fromJson(request, WebHookPayloadLotasPay.class);
			logger.info("Sip WH lotasPay :::::::" + lotasPay);
			
			SipWebHookResponse sipWebHookResponse = getLotasEventData(lotasPay.getSerialized_response());
			Sip sip = sipWebHookResponse.getData();
			logger.info("SIP WH sip Object :::::::" + sip);
			Sip sipDB= sipRepository.getCustomerBySourceIdAndclientSecret(sip.getId(),sip.getClient_secret());
			logger.info("Sip WH Customer Id :::: "+sipDB.getCustomerRecordId());
			if(sipDB.getSipNum() == null || sipDB.getSipNum().isEmpty()) { 
				sipService.saveSip(sip, sipDB.getCustomerRecordId(),false);
			}else {
				sip.setSipNum(sipDB.getSipNum());
				sip.setSipType(sipDB.getSipType());
				sipService.saveSipV2(sip, sipDB.getCustomerRecordId(),false);
			}
			
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("lotas-pay-payment-getway-envet Error ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}

	public SipWebHookResponse getLotasEventData(String encr_data) throws Exception {
		String key = webHookKey;
		byte[] iv = encr_data.substring(0, 16).getBytes();
		System.out.println("String : " + encr_data.substring(16));
		byte[] cipher_text = Base64.getMimeDecoder().decode(encr_data.substring(16).getBytes("UTF-8"));
		byte[] byte_key = key.getBytes();
		SecretKey secret_key = new SecretKeySpec(byte_key, 0, byte_key.length, "AES");
		String decr_data = decrypt(cipher_text, secret_key, iv);
		SipWebHookResponse sipWebHookResponse = new Gson().fromJson(decr_data, SipWebHookResponse.class);
		System.out.println("DeCrypted Text : " + sipWebHookResponse);
		return sipWebHookResponse;
	}

	public static String decrypt(byte[] cipherText, SecretKey key, byte[] IV) throws Exception {
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		SecretKeySpec keySpec = new SecretKeySpec(key.getEncoded(), "AES");
		IvParameterSpec ivSpec = new IvParameterSpec(IV);
		cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
		byte[] decryptedText = cipher.doFinal(cipherText);
		return new String(decryptedText);
	}
	
	@PostMapping(value = { "/flyyRefer" })
	public ResponsePacket<Object> flyyEvent(@RequestBody FlyyReferRequestDTO request) {
		try {
			logger.info("                                                                                                                                         :::: {} ",request);
			
			UserDetails referUser = this.userDetailRepository.findByCustomerId(request.getReferrer_ext_user_id());
			if(referUser!=null && !referUser.isPartner()) {
				logger.info("Flyy-Refer refer is not a partner customer ID :: {} ",request.getReferrer_ext_user_id());
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.INVALID_PARTNER_ID);
			}
			if(request.getName().equalsIgnoreCase("successful_user_referral")) {
				UserDetails user = this.userDetailRepository.findByCustomerId(request.getExt_user_id());
				if(user == null) {
					logger.info("Flyy-Refer Invalid customer ID :: {} ",request.getExt_user_id());
					return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.INVALID_CUSTOMER_ID);
				}
				
				user.setReferBy(request.getReferrer_ext_user_id());
				this.userDetailRepository.save(user);
				
				//Refer by updated on salesforce side
				String urlTemplate = UriComponentsBuilder.fromHttpUrl(partnerReferUpdateUrl)
				        .queryParam("customerId", "{customerId}")
				        .queryParam("partnerId", "{partnerId}")
				        .encode()
				        .toUriString();

				Map<String, String> params = new HashMap<>();
				params.put("customerId", request.getExt_user_id());
				params.put("partnerId", request.getReferrer_ext_user_id());
				
				
				logger.info("Flyy-Refer URL Request Packet:::: {} and Params :: {} ",urlTemplate,params);
				HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
				String response_str = restTemplate
							.exchange(urlTemplate, HttpMethod.GET, entity, String.class,params).getBody();
				
				logger.info("Flyy-Refer Response from Salesforce :::: {}", response_str);
				
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
			}
			logger.info("Flyy-Refer Invalid Request Name or Type :: {}", request);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.FAILED);
		} catch (Exception e) {
			logger.error("flyy-event Message Error ::: {} Error :: {} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	

	@PostMapping(value = { "/monexoUpiCallBack" })
	public ResponsePacket<Object> upiCallBackResponse(@RequestBody String request) {
		
		Response response = null;
		UpiStorageMandateData upidata = null;
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		try {
			if(request!= null) {
				 	response = new Gson().fromJson(request, Response.class);
				 		if(response != null) {
				 			if(response.getResCode() != null && 
				 					(response.getResCode().equals("00") || 
				 							response.getResCode().equals("000"))) {
				 				if(response.getTxnType().equalsIgnoreCase("CREATE")) {
				 					
				 					upidata = upiStorageMandateDataRepo.getUserByCustRefId(response.getOrgCustRefId());
				 					timestamp = commonUPI.getTimeStamp();
									upidata.setPayerName("");
									upidata.setTxnId(response.getTxnId());
									upidata.setTxnrefid(response.getTxnRefId());
									upidata.setCustRefId(response.getOrgCustRefId());
									if( response.getUMN() != null )
										upidata.setUmn(response.getUMN());
									upidata.setResdec("");
									upidata.setTimeStamp(response.getOrgTxnTimeStamp());
									upidata.setJsonField(request);
									upidata.setAmount(response.getAmount());
									upidata.setPayervpa(response.getPayeeVirAddr());
									upidata.setPayerVirAddr(response.getPayerVirAddr());
									upidata.setAmount(response.getAmount());
									upiStorageMandateDataRepo.save(upidata);
									//for one rupee execution put seperate function for one rupee execution
									upidata.setAmount("1.00");
									final UpiStorageMandateData autoDebtrequest = upidata;
									ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
									executorService.schedule(() -> sipServiceImpl.executeMandate(autoDebtrequest), 30, TimeUnit.SECONDS);
				 				}else if(response.getTxnType().equalsIgnoreCase("ExecuteMandate")) {
				 					
				 					upidata = upiStorageMandateDataRepo.getUserByCustRefId(response.getOrgCustRefId());
				 					if(response.getAmount().equals("1.00")) {
				 						
											upidata.setTxnId(response.getTxnId());
											upidata.setTxnrefid(response.getTxnRefId());
											upidata.setCustRefId(response.getOrgCustRefId());
												if( response.getUMN() != null )
													upidata.setUmn(response.getUMN());
											upidata.setResdec("");
											upidata.setTimeStamp(response.getOrgTxnTimeStamp());
											upidata.setErrorMessages("");
											upidata.setJsonField(request);
											upidata.setAmount(response.getAmount());
											upidata.setPayervpa(response.getPayeeVirAddr());
											upidata.setPayerVirAddr(response.getPayerVirAddr());
											upidata.setPaymentFlag("1");
											upidata.setRevokeTxnId("");
											upidata.setRevokeDate("");
											upidata.setNotificationJson("");
											upidata.setStatus_for_Multiple("");
											upidata.setAmount(response.getAmount());
											upiStorageMandateDataRepo.save(upidata);
					 					}else {
					 						upidata.setTxnId(response.getTxnId());
											upidata.setTxnrefid(response.getTxnRefId());
											upidata.setCustRefId(response.getOrgCustRefId());
												if( response.getUMN() != null )
													upidata.setUmn(response.getUMN());
											upidata.setResdec("");
											upidata.setTimeStamp(response.getOrgTxnTimeStamp());
											upidata.setErrorMessages("");
											upidata.setJsonField(request);
											upidata.setAmount(response.getAmount());
											upidata.setPayervpa(response.getPayeeVirAddr());
											upidata.setPayerVirAddr(response.getPayerVirAddr());
											//upidata.setPresentationOn("");
											upidata.setPaymentFlag("1");
											//upidata.setRevokeTxnId("");
											//upidata.setRevokeDate("");
											//upidata.setNotificationDate("");
											//upidata.setNotificationJson("");
											//upidata.setStatus_for_Multiple("");
											upidata.setAmount(response.getAmount());
											upiStorageMandateDataRepo.save(upidata);
					 					}				 					
				 				}
				 			}
				 		}
				 logger.info("monexoUpiCallBack :::::::" + response);
			}
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("monexoUpiCallBack ::: " + e.getMessage(), e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED);
		}
	}
	
}
