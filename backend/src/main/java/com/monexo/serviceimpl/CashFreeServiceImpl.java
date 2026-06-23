package com.monexo.serviceimpl;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.monexo.config.MonexoConstant;
import com.monexo.enm.OrderStatus;
import com.monexo.entity.AutoInvestment;
import com.monexo.entity.BankDetails;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.OrderDetails;
import com.monexo.entity.UserDetails;
import com.monexo.repository.AutoInvestmentRepository;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.OrderDetailsRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.CashFreeOrderRequest;
import com.monexo.request.CustomerDetails;
import com.monexo.request.OrderMeta;
import com.monexo.request.WebHookPayloadLotasPay;
import com.monexo.response.CashFreeOrderResponce;
import com.monexo.response.ResponsePacket;
import com.monexo.service.CashFreeService;

@Service
public class CashFreeServiceImpl implements CashFreeService {
	private static final Logger logger = LogManager.getLogger(CashFreeServiceImpl.class);

	
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	private BankDetailsSaveRepository bankSaveRepository;

	@Autowired
	private OrderDetailsRepository orderDetailRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	
	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	@Autowired 
	private OrderDetailsRepository orderDetailsRepository;

	@Value("${cash-free-return-url}")
	private String returnUrl;
	@Value("${cashfree.clientId}")
	private String clientId;

	@Value("${cashfree.clientsecret}")
	private String clientSecret;
	@Value("${cashfree.notify-url}")
	private String notifyUrl;
	
	@Value("${cashfree.order-url}")
	private String orderUrl;
	
	@Value("${serverDown.mail.to}")
	private String to;
	
	@Autowired
	CommonService commonService;
	
	@Autowired
	AutoInvestmentRepository autoInvestmentRepository;
	

	@Transactional
	@Override
	public ResponsePacket<Object> orderCreate(CashFreeOrderRequest request,boolean isPartnerPaymentLink,String partnerId) {
		
		logger.info("CashFreeOrderRequest :: request Packet ::: "+request);
		if(request == null || request.getCustomer_details() == null) {
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("400"), MonexoConstant.INVALID_CUSTOMER_DETAILS);
		}
		UserDetails userDetails = this.userDetailRepository.findByCustomerId(request.getCustomer_details().getCustomer_id());
		if (userDetails == null) {
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("400") , MonexoConstant.INVALID_CUSTOMER_ID);
		}
		if(TextUtils.isEmpty(request.getCustomer_details().getCustomer_phone()) || TextUtils.isEmpty(request.getCustomer_details().getCustomer_email())) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400") , MonexoConstant.PROVIDE_CUSTOMER_DETAILS);
		}
		if(!userDetails.getPhoneNumber().equals(request.getCustomer_details().getCustomer_phone())) {
			return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("400"), MonexoConstant.INVALID_PHONE_NUMBER);
		}
		
		String expiredate=null;
		String fExpiryDate = null;
		Calendar calendar = Calendar.getInstance();
		
		if(isPartnerPaymentLink) {
		    calendar.add(Calendar.HOUR, 48);
		}else {
		    calendar.add(Calendar.MINUTE, 20);
		}
		Date dateFirtCollection = calendar.getTime();
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'+05:30'");
	    expiredate = sdf.format(dateFirtCollection);
	    SimpleDateFormat sdfFE = new SimpleDateFormat("dd-MM-yyyy', 'HH:mm");
 		fExpiryDate = sdfFE.format(dateFirtCollection);
 		
	    OrderMeta ordermeta = new OrderMeta();
	    ordermeta.setNotify_url(notifyUrl);
	    ordermeta.setReturn_url(returnUrl);
		
	    request.setOrder_meta(ordermeta);
	    request.setOrder_expiry_time(expiredate);

	    CustomerDetails customerDetails = request.getCustomer_details();
	    BankDetails bankDetails = bankSaveRepository.getBankDetailsIfscCode(request.getIfscCode());
	    BankDetailsSave customerBankDetails = bankSaveRepository.findByCustomerId(customerDetails.getCustomer_id());
	    customerDetails.setCustomer_bank_account_number(customerBankDetails.getAccountNumber());
	    customerDetails.setCustomer_bank_ifsc(customerBankDetails.getIfscCode());
	    if(bankDetails.getBankCode()!=null)
	    customerDetails.setCustomer_bank_code(Integer.parseInt(bankDetails.getBankCode()));
	    request.setCustomer_details(customerDetails);
	    
		
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.add("x-client-id", clientId);
		headers.add("x-client-secret", clientSecret);
		headers.add("x-api-version", "2022-09-01");
		
		logger.info("CashFreeOrderRequest ::Final request Packet ::: "+request);
		HttpEntity<CashFreeOrderRequest> entity = new HttpEntity<CashFreeOrderRequest>(request, headers);

		try {
			CashFreeOrderResponce st = restTemplate.exchange(orderUrl, HttpMethod.POST,
					entity, CashFreeOrderResponce.class).getBody();
			OrderDetails orderDetais = new OrderDetails();
			if(st!=null && !TextUtils.isEmpty(st.getOrder_id()) ) {
				
				orderDetais.setOrderId(st.getOrder_id());
				orderDetais.setOrderAmount(st.getOrder_amount());
				orderDetais.setOrderCurrency(request.getOrder_currency());
				orderDetais.setCustomerId(request.getCustomer_details().getCustomer_id());
				
				if (OrderStatus.ACTIVE.name().equalsIgnoreCase(st.getOrder_status())) {
					orderDetais.setOrderStatus(OrderStatus.ACTIVE);
				} 
				else {
					orderDetais.setOrderStatus(OrderStatus.PENDING);
				}

				orderDetais.setPaymentSessionId(st.getPayment_session_id());
				orderDetais.setIp(request.getIp());
				orderDetais.setOrderExpiryTime(expiredate);
				orderDetais.setPartnerId(partnerId);
 				
				List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(customerDetails.getCustomer_id());
				if(orders.isEmpty() && orders.size() == 0)
					orderDetais.setFirstFundTransfer(true);
				else
					orderDetais.setFirstFundTransfer(false);
				

				if(bankDetails.getBankCode() == null)
					orderDetais.setTxMsg(bankDetails.getBankName()+" is not enabled for online payment.");
				orderDetais.setBankCode(bankDetails.getBankCode());
				 this.orderDetailRepository.save(orderDetais);
				 //for frontend convenient
	 			orderDetais.setOrderExpiryTime(fExpiryDate);
				 commonService.saveApiLogs("cashfree",request.getCustomer_details().getCustomer_id(), true,"pass");
				 return new ResponsePacket<Object>(orderDetais,MonexoConstant.statusCode.get("200"),MonexoConstant.ORDER_CREATED);
			}
			commonService.saveApiLogs("cashfree",request.getCustomer_details().getCustomer_id(), false,"CashFreeOrderResponse is null");
			return new ResponsePacket<Object>(orderDetais,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		} catch (RestClientException e) {

			commonService.saveApiLogs("cashfree",request.getCustomer_details().getCustomer_id(), false,e.getMessage());
			
			logger.error( "CashFreeServiceImpl Error ::: "+e.getMessage(),e);
			
			try {
				Map<String, Object> templateObject = new HashMap<>();
				
				if(e.getMessage().contains("Source Unavailable")||e.getMessage().contains("Gateway Timed Out") || e.getMessage().contains("UNAVAILABLE") || e.getMessage().contains("Insufficient Credits") || e.getMessage().contains("Unauthorized Access")) {
					
					String message = "Cashfree service is down. User will not be able to add any fund. Please connect with cashfree";
					templateObject.put("customerName", userDetails.getFullName());
					templateObject.put("message", message);
					String[] toArr = to.split(",");
					emailServiceImpl.sendServerDownMail(templateObject,toArr);
					
				}
			}
			
			catch (Exception ex) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}

			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
		
	}

	@Override
	public ResponsePacket<OrderDetails> getOrderById(String orderId) {
		logger.info("getOrderById :: request Packet ::: customerId:"+orderId);
		OrderDetails order = orderDetailRepository.findByOrderId(orderId);
		if(order == null)
			return new ResponsePacket<OrderDetails>(null,MonexoConstant.statusCode.get("204"),MonexoConstant.RECORD_NOT_FOUND);
		if(order.getOrderStatus().equals(OrderStatus.FAILED)&& order.getErrorSource().equalsIgnoreCase("bank"))
			return new ResponsePacket<OrderDetails>(order,MonexoConstant.statusCode.get("200"),order.getErrorDescription());
		return new ResponsePacket<OrderDetails>(order,MonexoConstant.statusCode.get("200"),order.getTxMsg());
	}
	
	@Override
	public ResponsePacket<Object> getFirstFundtransfer(String customerId){
		try {
			List<OrderDetails> orders = orderDetailsRepository.findByFirstOrderDone(customerId);
			String orderStatus = orderDetailsRepository.findOrderStatusByCustomerId(customerId);
			AutoInvestment autoInv=autoInvestmentRepository.findAutoInvestmentByCustomerId(customerId);
			logger.info("First FundTransfer orders.size() "+orders.size()+" orderStatus "+orderStatus+" autoInv.getEnable() "+autoInv.getEnable());
			boolean ftStatus = false;
			System.out.println("autoInv.getEnable():::::"+autoInv.getEnable());
			if(orders.size() == 1 && orderStatus.equalsIgnoreCase("SUCCESS") && autoInv.getEnable() == null || autoInv.getEnable()) {
				ftStatus = true;
			}				
			logger.info("First FundTransfer CID "+customerId+" status "+ftStatus);
			return new ResponsePacket<Object>(ftStatus,MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("error while getFirstFundtransfer"+e.getMessage(), e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
		

	}

	
}
