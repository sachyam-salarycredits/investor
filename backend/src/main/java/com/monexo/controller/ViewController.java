package com.monexo.controller;

import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.monexo.enm.OrderStatus;
import com.monexo.entity.OrderDetails;
import com.monexo.entity.UserDetails;
import com.monexo.proxy.SFTokenClient;
import com.monexo.repository.OrderDetailsRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.CustomerDetails;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.SalesForceTokenResponse;
import com.monexo.serviceimpl.CommonService;
import com.utility.HeaderComponent;

@Controller
public class ViewController {
//	@Value("${salesforce.token.username}")
//	private String userName;
//
//	@Value("${salesforce.token.password}")
//	private String password;
//
//	@Value("${salesforce.token.grant_type}")
//	private String grant_type;
//
//	@Value("${salesforce.token.client_id}")
//	private String client_id;
//
//	@Value("${salesforce.token.client_secret}")
//	private String client_secret;
	@Value("${salesforce.apiurl.email-verify}")
	private String emailVerifyUrl;
	
	@Autowired
	private OrderDetailsRepository orderDetailRepository;
	
	@Autowired
	private SipRepository sipRepository;
	
//	@Autowired
//	private SFTokenClient sfTokenClient;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	HeaderComponent headerComponent;
	

	@Autowired
	private RestTemplate restTemplate;
	
	@Autowired
	UserDetailRepository userDetailRepository;
	
	private static final Logger logger = LogManager.getLogger(ViewController.class);
	
	public String getSalesForceToken() {
//		SalesForceTokenResponse sfToken = this.sfTokenClient.getSFToken(userName, password, grant_type, client_id,
//				client_secret);
		return commonService.getSalesfToken();
	}
	@GetMapping("/activeAccount/{cid}")
	public String accountActive(@PathVariable String cid,Model model) {
		String view = null;
		
		try {
			CustomerDetails customerDetails = new CustomerDetails();
			customerDetails.setCustomer_id(cid);
			HttpEntity<CustomerDetails> entity = new HttpEntity<CustomerDetails>(
					customerDetails, headerComponent.getHttpHeader(getSalesForceToken()));
			String response = restTemplate.exchange(emailVerifyUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket resp = new Gson().fromJson(response, SalesForceResponsePacket.class);
			logger.info("accountActive resoponse=== "+resp);
			if(resp.getStatusCode().equals("200")) {
				model.addAttribute("accountActive", true);
				model.addAttribute("title", "account-active");
			}else {
				model.addAttribute("accountActiveFailed", true);
				model.addAttribute("title", "Failed to verify");
			}
			
			
			UserDetails  user = userDetailRepository.findByCustomerId(cid);//cid
			if(user == null){
				view = "message_view";
			}else {
				if(user.isPartner() || user.isEmployee()) 
						view = "message_view_partner";
				else 
						view = "message_view";
			}
			
		} catch (Exception e) {
			logger.error(" Error ::: " + e.getMessage(), e);
			model.addAttribute("accountActiveFailed", true);			
			model.addAttribute("title", "Failed to verify");			
		}
		return view;
		
	}
	@GetMapping("/t-c")
	public String tandc() {
		
		return "t_and_c";
	}
	 @GetMapping("img/monexo-logo-for-tc.png")
	    public ResponseEntity<byte[]> getMonexologotc() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/monexo-logo-for-tc.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/phone-call.png")
	    public ResponseEntity<byte[]> getPhonecall() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/phone-call.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/envelope.png")
	    public ResponseEntity<byte[]> getEnvelope() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/envelope.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/g-play.png")
	    public ResponseEntity<byte[]> getGplay() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/g-play.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/i-play.png")
	    public ResponseEntity<byte[]> getIplay() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/i-play.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/monexo-logo.png")
	    public ResponseEntity<byte[]> getMonexologo() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/monexo-logo.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/monexo-logo-partner.png")
	    public ResponseEntity<byte[]> getPartnermonexologo() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/monexo-logo-partner.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
		@GetMapping("img/correct.png")
	    public ResponseEntity<byte[]> getCorrect() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/correct.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/twitter.png")
	    public ResponseEntity<byte[]> getTwitter() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/twitter.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/instagram.png")
	    public ResponseEntity<byte[]> getInstagram() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/instagram.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/linkedin.png")
	    public ResponseEntity<byte[]> getLinkedin() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/linkedin.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	    @GetMapping("img/facebook.png")
	    public ResponseEntity<byte[]> getFacebook() throws IOException {
	        InputStream inputStream = getClass().getResourceAsStream("/static/img/facebook.png");
	        byte[] imageBytes = IOUtils.toByteArray(inputStream);
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.IMAGE_PNG);
	        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
	    }
	@GetMapping("/txn")
	public String txn(@RequestParam String order_id,Model model) {
		
		OrderDetails order= orderDetailRepository.findByOrderId(order_id);
		String txnMsg = "";
		
		model.addAttribute("txnFlag", true);
		
		if(order == null) {
			txnMsg = "RECORD NOT FOUND";
			model.addAttribute("status", "RNF");
			return "message_view";
		}
		
		
		 if(order.getOrderStatus().name().equals(OrderStatus.ACTIVE.name())) {
			txnMsg = "Transaction in process please wait...";
		}else if(order.getOrderStatus().name().equals(OrderStatus.SUCCESS.name())) {
			txnMsg = "Transaction successfully";
		}else if(order.getOrderStatus().name().equals(OrderStatus.FAILED.name())) {
			txnMsg = "Transaction failed";
		}else {
			txnMsg = "Something went wrong.";
		}
		model.addAttribute("status", order.getOrderStatus().name());
		model.addAttribute("txnMsg", txnMsg);
		
		return "message_view";
	}
	@GetMapping("/sip-txn")
	public String siptxn(@RequestParam String client_secret,@RequestParam boolean livemode,@RequestParam String source_id,Model model) {
		
		
		logger.info("sip-txn source_id = "+source_id+", livemode= "+livemode+ ", client_secret : "+client_secret);
		String status= sipRepository.getStatusBySourceIdAndclientSecretAndLiveMode(source_id,client_secret,livemode);
		
		logger.info("    Status ::: "+status);
		
		String txnMsg = "";
		model.addAttribute("sipTxnFlag", true);
		if(status == null) {
			txnMsg = "RECORD NOT FOUND";
			model.addAttribute("status", "RNF");
			return "message_view";
		}
		
		
		model.addAttribute("status", status);
		model.addAttribute("txnMsg", txnMsg);
		
		return "message_view";
	}
	@GetMapping("/partner-t-c")
	public String partnerTandC() {
		return "partner_t_and_c";
	}
	

	/*
	 * @GetMapping("/verify-otp") public String verifyOtp() { return "otp-verify"; }
	 */
	
	@GetMapping("/txn-partner")
	public String txnpartner(@RequestParam String order_id,@RequestParam String order_token,Model model) {
		
		OrderDetails order= orderDetailRepository.findByOrderId(order_id);
		String txnMsg = "";
		
		model.addAttribute("txnFlag", true);
		
		if(order == null) {
			txnMsg = "RECORD NOT FOUND";
			model.addAttribute("status", "RNF");
			return "message_view_partner";
		}
		
		
		 if(order.getOrderStatus().name().equals(OrderStatus.ACTIVE.name())) {
			txnMsg = "Transaction in process please wait...";
		}else if(order.getOrderStatus().name().equals(OrderStatus.SUCCESS.name())) {
			txnMsg = "Transaction successfully";
		}else if(order.getOrderStatus().name().equals(OrderStatus.FAILED.name())) {
			txnMsg = "Transaction failed";
		}else {
			txnMsg = "Something went wrong.";
		}
		model.addAttribute("status", order.getOrderStatus().name());
		model.addAttribute("txnMsg", txnMsg);
		
		return "message_view_partner";
	}
	
	
	@GetMapping("/sip-txn-partner")
	public String siptxnpartner(@RequestParam String client_secret,@RequestParam boolean livemode,@RequestParam String source_id,Model model) {
		
		
		logger.info("sip-txn source_id = "+source_id+", livemode= "+livemode+ ", client_secret : "+client_secret);
		String status= sipRepository.getStatusBySourceIdAndclientSecretAndLiveMode(source_id,client_secret,livemode);
		
		logger.info("    Status ::: "+status);
		
		String txnMsg = "";
		model.addAttribute("sipTxnFlag", true);
		if(status == null) {
			txnMsg = "RECORD NOT FOUND";
			model.addAttribute("status", "RNF");
			return "message_view_partner";
		}
		
		
		model.addAttribute("status", status);
		model.addAttribute("txnMsg", txnMsg);
		
		return "message_view_partner";
	}
	
	@GetMapping("/redirectView")
	public String  redirectView(Model model) {
		String view = null;
		try {
				model.addAttribute("redirectView", true);
				view = "message_view";
		} catch (Exception e) {
			logger.error(" Error ::: " + e.getMessage(), e);			
		}
		return view;
	}
	
}
