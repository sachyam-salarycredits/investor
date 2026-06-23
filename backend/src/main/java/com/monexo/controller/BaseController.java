package com.monexo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

import com.monexo.entity.StatusTable;
import com.monexo.proxy.SFTokenClient;
import com.monexo.repository.ScreenStateRepository;
import com.monexo.repository.StatusTableRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.SalesForceTokenResponse;
import com.monexo.service.AuthorizedSignatoryservice;
import com.monexo.service.AutoinvestmentService;
import com.monexo.service.BankDetailService;
import com.monexo.service.BankDetailsSaveService;
import com.monexo.service.CashFreeService;
import com.monexo.service.ChequeDepositService;
import com.monexo.service.CustomerIdService;
import com.monexo.service.CustomerIdsService;
import com.monexo.service.CustomerStageService;
import com.monexo.service.FileUploadDownloadService;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.MipService;
import com.monexo.service.NomineeDetailsService;
import com.monexo.service.PanService;
import com.monexo.service.SipService;
import com.monexo.service.StatusCheckService;
import com.monexo.service.UpdateUserAddressService;
import com.monexo.service.UserService;
import com.monexo.serviceimpl.CommonService;
import com.monexo.serviceimpl.PennyDropServiceImpl;
import com.monexo.serviceimpl.SalesforceServiceImpl;
import com.utility.HeaderComponent;

public class BaseController {
	
	

	@Autowired
	protected ScreenStateRepository screenStateRepository;
	
	@Autowired
	protected StatusTableRepository statusTableRepository; 
	
	@Autowired
	protected StatusCheckService statusCheckService;
	@Autowired
	protected SipService sipService;

	@Autowired
	protected UserDetailRepository userDetailRepository;
	
	@Autowired
	protected PennyDropServiceImpl pennyDropServiceImpl;
	
	@Autowired
	protected PanService panService;
	@Autowired
	protected NomineeDetailsService detailsService;
	@Autowired
	protected CustomerIdsService customerIdsService;

	@Autowired
	protected CustomerStageService customerStageService;

	@Autowired
	protected UserService userService;
	@Autowired
	protected SalesforceServiceImpl salesforceServiceImpl;

	@Autowired
	protected CommonService commonService;
	@Autowired
	protected CustomerIdService customerIdService;
	
	@Autowired
	protected UpdateUserAddressService addressService;
	
	@Autowired
	protected AutoinvestmentService autoinvestmentService;
	

	@Autowired
	protected BankDetailService service;
	
	@Autowired
	protected BankDetailsSaveService bankDetailsSaveService;

	@Autowired
	protected FileUploadDownloadService fileUploadDownloadService;
	
	@Autowired
	protected CashFreeService cashFreeService;
	
	@Autowired
	protected ChequeDepositService chequeDepositService;
	@Autowired
	protected AuthorizedSignatoryservice authorizedSignatoryservice;

	@Autowired
	protected SFTokenClient sfTokenClient;

	@Autowired
	protected HeaderComponent headerComponent;
	
	@Autowired
	protected RestTemplate restTemplate;
	
	@Autowired
	protected MipService mipService;
	
	@Autowired
	protected FlyyTriggerService flyyTriggerService;
	
//	@Value("${salesforce.token.username}")
//	protected String userName;
//
//	@Value("${salesforce.token.password}")
//	protected String password;
//
//	@Value("${salesforce.token.grant_type}")
//	protected String grant_type;
//
//	@Value("${salesforce.token.client_id}")
//	protected String client_id;
//
//	@Value("${salesforce.token.client_secret}")
//	protected String client_secret;
	
	@Value("${salesforce.apiurl.statement}")
	protected String statementUrl;
	
	@Value("${salesforce.apiurl.partnerStatement}")
	protected String partnerStatementUrl;
	
	
	/* Primary and secondary marcket */
	@Value("${salesforce.apiurl.get_fundTrasfer_data}")
	protected String getFundTrasferData;

	@Value("${salesforce.apiurl.get_SecondaryMarketplace_data}")
	protected String getSecondaryMarketplace;

	@Value("${salesforce.apiurl.primary_market_loan_detail}")
	protected String primaryMarketLoanDetail;

	@Value("${salesforce.apiurl.market_loan_checkOut}")
	protected String marketLoanCheckOut;

	@Value("${salesforce.apiurl.redimption_loan_amount}")
	protected String redimptionLoanAmountUrl;

	@Value("${salesforce.apiurl.secondery_marketplace_endpoint}")
	protected String secondMarketPlace;

	@Value("${salesforce.apiurl.secondary_market_loan}")
	protected String secondaryMarketLoan;

	@Value("${salesforce.apiurl.rest_secondary_market_placeDetails}")
	protected String RestSecondaryMarketPlaceDetails;

	@Value("${salesforce.apiurl.primary_market_loan}")
	protected String getPrimaryMarketData;

	@Value("${salesforce.apiurl.update_Redimpition_endpoint}")
	protected String redimptionLoanUpdate;

	protected String getSalesForceToken() {
//		SalesForceTokenResponse sfToken = this.sfTokenClient.getSFToken(userName, password, grant_type, client_id,
//				client_secret);
		return commonService.getSalesfToken();
	}

}
