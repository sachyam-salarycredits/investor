package com.monexo.serviceimpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.controller.MoEngageController;
import com.monexo.dto.BusinessIncreaseDTO;
import com.monexo.dto.DashboardSummaryDTO;
import com.monexo.dto.MonthlyInvesterUserDetails;
import com.monexo.dto.PartnerClientDTO;
import com.monexo.entity.AadharVerificationDetails;
import com.monexo.entity.AuthorizedSignatory;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.ChequeDeposit;
import com.monexo.entity.FundsTransfer;
import com.monexo.entity.NomineeDetails;
import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.entity.UserDetails;
import com.monexo.entity.sip.Sip;
import com.monexo.proxy.SFTokenClient;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AppsFlyerUserRequest;
import com.monexo.request.CommonRequest;
import com.monexo.request.DashboardSummaryRequest;
import com.monexo.request.MipOptionRequest;
import com.monexo.request.PartnerClientRequest;
import com.monexo.request.SFAutoInvestment;
import com.monexo.request.UpdateRequest;
import com.monexo.request.Withdrawal;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.UserDetailsREsponce;
import com.monexo.service.AppsFlyerService;
import com.monexo.service.SalesforceService;
import com.utility.HeaderComponent;

@Service
public class SalesforceServiceImpl implements SalesforceService {
	private static final Logger logger = LogManager.getLogger(SalesforceServiceImpl.class);


	@Value("${salesforce.apiurl.auto_invest_push_endpoint}")
	private String autoInvestUrl;
	@Value("${salesforce.apiurl.mip_auto_invest_update_push_endpoint}")
	private String mip_auto_invest_update_push_endpoint;

	@Value("${salesforce.apiurl.bank_nominee_push_endpoint}")
	private String bankNomineeUrl;

	@Value("${salesforce.apiurl.authorised_signatory_endpoint}")
	private String authorisedSignatoryUrl;

	@Value("${salesforce.apiurl.adhar_update_endpoint}")
	private String adharUpdateUrl;

	@Value("${salesforce.apiurl.mip_endpoint}")
	private String mipUrl;

	@Value("${salesforce.apiurl.sip_endpoint}")
	private String sipUrl;

	@Value("${salesforce.apiurl.cheque_upload_endpoint}")
	private String chequeuploadUrl;

	@Value("${salesforce.apiurl.bank_details_endpoint}")
	private String bankdetailsUrl;

	@Value("${salesforce.apiurl.office_address_endpoint}")
	private String officeAddresslsUrl;

	@Value("${salesforce.apiurl.residence_address_endpoint}")
	private String residenceaddresslsUrl;

	@Value("${salesforce.apiurl.listOf_customerIds_endpoint}")
	private String listOfCustomerIdslsUrl;

	@Value("${salesforce.apiurl.penny_drop_endpoint}")
	private String pennyDropUrl;

	@Value("${salesforce.apiurl.fundtransfer_endpoint}")
	private String fundtransferUrl;
	
	@Value("${salesforce.apiurl.update_profile_url}")
	private String updateProfileUrl;
	@Value("${salesforce.apiurl.withdrawal_url}")
	private String withdrawalUrl;

	@Autowired
	private SFTokenClient sfTokenClient;

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	HeaderComponent headerComponent;

	@Autowired
	private CommonService commonService;
	
	@Value("${salesforce.apiurl.partnerclientUrl}")
	private String partnerClientUrl;
	
	@Value("${salesforce.apiurl.dashboardSummaryUrl}")
	private String dashboardSummaryUrl;
	
	@Value("${salesforce.apiurl.partnerBusinessIncrease}")
	private String partnerBusinessIncrease;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private AppsFlyerService appsFlyerService;
	
	
	@Value("${salesforce.apiurl.portfolioDetails}")
	private String portfolioDetails;
	
	public String getSalesForceToken() {
		return commonService.getSalesfToken();
	}
	
	public String getSalesfTokenByPassword() {
		return commonService.getSalesfTokenByPassword();
	}
	
	
	@Value("${salesforce.apiurl.portfolioRiskDetails}")
	private String portfolioRiskDetails;
	
	@Value("${salesforce.apiurl.monthlyInvesterReport}")
	private String monthlyInvesterReport;
	
	@Autowired
	private MoEngageController moEngageController;
	
	

	@Override
	public SalesForceResponsePacket pushAutoInvest(SFAutoInvestment autoInvestment) {
		try {
			logger.info("pushAutoInvest :: request=" + autoInvestment);
			HttpEntity<SFAutoInvestment> entity = new HttpEntity<SFAutoInvestment>(autoInvestment,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(autoInvestUrl, HttpMethod.PUT, entity, String.class).getBody();

			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushAutoInvest :: " + response);
			return response;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error " + e.getMessage(), e);

			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushBankNominee(NomineeDetails nomineeDetails) {
		try {
			logger.info("pushBankNominee :: request=" + nomineeDetails);
			HttpEntity<NomineeDetails> entity = new HttpEntity<NomineeDetails>(nomineeDetails,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(bankNomineeUrl, HttpMethod.PUT, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushBankNominee :: " + response);
			return response;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error " + e.getMessage(), e);

			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushAuthorisedSignatory(AuthorizedSignatory authorizedSignatory) {
		try {
			logger.info("pushAuthorisedSignatory :: request= {}", authorizedSignatory);
			HttpEntity<AuthorizedSignatory> entity = new HttpEntity<AuthorizedSignatory>(authorizedSignatory,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(authorisedSignatoryUrl, HttpMethod.PUT, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);			
			logger.info("pushAuthorisedSignatory :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("Error :: {} pushAuthorisedSignatory :: {}", e.getMessage(), e);

			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushAadharDetail(AadharVerificationDetails aadharVerificationDetails) { 
		try {
			logger.info("aadharVerificationDetails requeest ::::: " + aadharVerificationDetails);
			HttpEntity<AadharVerificationDetails> entity = new HttpEntity<AadharVerificationDetails>(
					aadharVerificationDetails, headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(adharUpdateUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);	
			logger.info("pushAadharDetail :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushMip(MipOptionRequest mipOptionRequest) {
		try {
			logger.info("mipOptionRequest requeest Packet for salesforce  ::::: " + mipOptionRequest);
			HttpEntity<MipOptionRequest> entity = new HttpEntity<MipOptionRequest>(mipOptionRequest,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(mipUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushMip :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushSip(Sip sip) {
		try {
			SalesForceResponsePacket response = null;
			if(sip.getMandate() ==null) {
				response = new SalesForceResponsePacket("Invalid mandate","204");
				logger.info("Sip Response ::: Mandate null ::::: {}",  sip);
				return response;
			}
			logger.info("sip requeest Packet for salesforce  ::::: {}" , sip);
			HttpEntity<Sip> entity = new HttpEntity<Sip>(sip, headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(sipUrl, HttpMethod.POST, entity, String.class).getBody();
			 response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushSip :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("Error:: {} PUSH SIP :: {} " ,e.getMessage(), e);

			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushChequeUpload(ChequeDeposit chequeDeposit) {
		try {
			logger.info("chequeDeposit requeest= " + chequeDeposit);
			HttpEntity<ChequeDeposit> entity = new HttpEntity<ChequeDeposit>(chequeDeposit,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(chequeuploadUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushChequeUpload :: " + response);
			return response;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Autowired
	private BankDetailsSaveRepository bankDetailsSaveRepository;
	
	@Override
	public SalesForceResponsePacket saveBankDetails(BankDetailsSave bankDetailsSave) { 
		try {
//			bankDetailsSaveRepository.getById(1)
			logger.info("saveBankDetails requeest= " + bankDetailsSave);
			HttpEntity<BankDetailsSave> entity = new HttpEntity<BankDetailsSave>(bankDetailsSave,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(bankdetailsUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("saveBankDetails :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket updateOfficeAddress(OfficeAddress officeAddress) {
		try {
			logger.info("updateOfficeAddress requeest= " + officeAddress);
			HttpEntity<OfficeAddress> entity = new HttpEntity<OfficeAddress>(officeAddress,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(officeAddresslsUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("updateOfficeAddress :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushResidenceAddress(ResidenceAddress residenceAddress) {
		try {
			logger.info("pushResidenceAddress requeest= " + residenceAddress);
			HttpEntity<ResidenceAddress> entity = new HttpEntity<ResidenceAddress>(residenceAddress,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(residenceaddresslsUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushResidenceAddress :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushListOfCustomerIds(List<UserDetailsREsponce> phoneNumber) {
		try {
			HttpEntity<UserDetailsREsponce> entity = new HttpEntity<UserDetailsREsponce>(
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(listOfCustomerIdslsUrl, HttpMethod.GET, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushListOfCustomerIds :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushPennyDrop(BankDetailsSave bankDetailsSave) { 
		try {
			logger.info("pushPennyDrop requeest= " + bankDetailsSave);
			HttpEntity<BankDetailsSave> entity = new HttpEntity<BankDetailsSave>(bankDetailsSave,
					headerComponent.getHttpHeader(getSalesForceToken()));
			// SalesForceResponsePacket responset =
			// "https://monexofin--fmonexoind.my.salesforce.com/services/apexrest/PennyDrop";
			String response_str = restTemplate
					.exchange(pennyDropUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushPennyDrop :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket pushFunds(FundsTransfer fundtransferresult) { 

		try {
			logger.info("pushFunds requeest= {}",  fundtransferresult);
			HttpEntity<FundsTransfer> entity = new HttpEntity<FundsTransfer>(fundtransferresult,
					headerComponent.getHttpHeader(getSalesfTokenByPassword()));
			// SalesForceResponsePacket responset =
			// "https://monexofin--fmonexoind.my.salesforce.com/services/apexrest/PennyDrop";
			String responseStr = restTemplate
					.exchange(fundtransferUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(responseStr, SalesForceResponsePacket.class);
			logger.info("pushFunds :: {}", response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

	@Override
	public SalesForceResponsePacket updateProfile(UpdateRequest updateRequest) { 

		logger.info("updateProfile Request Packet :: " + updateRequest);
		try {
			HttpEntity<UpdateRequest> entity = new HttpEntity<UpdateRequest>(updateRequest,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(updateProfileUrl, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("updateProfile :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
	}

//	private boolean success(SalesForceResponsePacket response) {
//		if (response == null)
//			return new SalesForceResponsePacket("204",MonexoConstant.FAILED_TO_SAVE);
//		else if (response.getStatusCode().equals("200"))
//			return true;
//		return new SalesForceResponsePacket("204",MonexoConstant.FAILED_TO_SAVE);
//	}

	@Override
	public SalesForceResponsePacket pushMipAutoInvestTongle(CommonRequest commonRequest) {
		
		logger.info("pushMipAutoInvestTongle Request Packet :: " + commonRequest);
		try {
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(commonRequest,
					headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
					.exchange(mip_auto_invest_update_push_endpoint, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			logger.info("pushMipAutoInvestTongle :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new SalesForceResponsePacket(MonexoConstant.FAILED_TO_SAVE,"204");
		}
		// TODO Auto-generated method stub
	}

	@SuppressWarnings("unchecked")
	@Override
	public ResponsePacket<Object> withdrawal(List<Withdrawal> withdrawal) {
		logger.info("withdrawal Request Packet :: " + withdrawal);
		try {
			HttpEntity<List<Withdrawal>> entity = new HttpEntity<List<Withdrawal>>(withdrawal,
					headerComponent.getHttpHeader(getSalesfTokenByPassword()));
			String response_str = restTemplate
					.exchange(withdrawalUrl, HttpMethod.POST, entity, String.class).getBody();
			ResponsePacket<Object> response = new Gson().fromJson(response_str, ResponsePacket.class);
			
			if(response.getStatusCode().equals("200")) {
				String os = userDetailRepository.findByCustomerId(withdrawal.get(0).getCustomerId()).getOsType();
				
				AppsFlyerUserRequest appsFlyRequest = new AppsFlyerUserRequest();
				logger.info("Appsfly withdrawal fundtrasfer Request entered: ");
				appsFlyRequest.setOs(os !=null ? os : MonexoConstant.ANDROID );
				appsFlyRequest.setCustomerId(withdrawal.get(0).getCustomerId());
				appsFlyRequest.setEvent(MonexoConstant.AF_WITHDRAWAL);
				appsFlyRequest.setRevenue(String.valueOf(withdrawal.get(0).getAmount()));
				logger.info("Appsfly withdrawal fundtrasfer exited: ");
				appsFlyerService.appsFlyTriggerEvent(appsFlyRequest);
				logger.info("Appsfly withdrawal fundtrasfer Request: {}",appsFlyRequest);
				
				Map<String, Object> map = new HashMap<String, Object>();
				try {
					logger.info("moengage event Customer id:::::"+withdrawal.get(0).getAmount());
					map.put("withdraw_amount", withdrawal.get(0).getAmount());
					moEngageController.convertMOEvent(MonexoConstant.MOTYPE_EVENT, withdrawal.get(0).getCustomerId(), map,MonexoConstant.MOACTION_WITHDRAWAL);

				}catch (Exception e) {
					logger.error("Error for moEngage event trigger " + e.getMessage() + "  " + e);
				}
			}
			
			logger.info("withdrawal Response :: " + response);
			return response;
		} catch (Exception e) {
			logger.error("withdrawal Error " + e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}

	@Override
	public ResponsePacket<Object> getPartnerClient(PartnerClientRequest request) {
		logger.info("partnerClient Request Packet :: ");
		try {
			
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(partnerClientUrl)
			        .queryParam("pageNo", "{pageNo}")
			        .queryParam("customerId", "{customerId}")
			        .queryParam("filterBy", "{filterBy}")
			        .encode()
			        .toUriString();

			Map<String, String> params = new HashMap<>();
			params.put("pageNo", request.getPageNo());
			params.put("customerId", request.getCustomerId());
			params.put("filterBy", request.getFilterBy());
	
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
						.exchange(urlTemplate, HttpMethod.GET, entity, String.class,params).getBody();
			logger.info(" partnerClient response Packet {}",response_str);
			PartnerClientDTO partnerClientDTO = null;
			if(response_str != null) {
				ObjectMapper om = new ObjectMapper();
				try {
					partnerClientDTO = om.readValue(response_str, PartnerClientDTO.class);
				} catch (JsonProcessingException e) {
				 logger.error("JsonProcessingException :: {}", e.getMessage());
				}
					if(partnerClientDTO.getData().getRefferes() != null) {
						logger.info(" reffers entretd:: {}",partnerClientDTO.getData().getRefferes());
							for(int i=0; i<partnerClientDTO.getData().getRefferes().size();i++) {
								String url =commonService.getProfileImageUrlByCid(partnerClientDTO.getData().getRefferes().get(i).getCustomerId());
								partnerClientDTO.getData().getRefferes().get(i).setProfileImageUrl(url!=null?url:"");
								
							}
						logger.info(" reffers exited:: {}",partnerClientDTO.getData().getRefferes());
					}
					logger.info("partnerClient Response:: {}", partnerClientDTO);
					return new ResponsePacket<Object>(partnerClientDTO.getData(), partnerClientDTO.getStatusCode() + "", partnerClientDTO.getMessage());
			}else {
				logger.warn("PartnerClientSalseforce response is null");
				return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
			}
			
		} catch (Exception e) {
			logger.error("partnerClient ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
	
	@Override
	public ResponsePacket<Object> getDashboardSummary(DashboardSummaryRequest request){
		logger.info("DashboardSummary Request Packet :: ");
		try {
			
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(dashboardSummaryUrl)
			        .queryParam("customerId", "{customerId}")
			        .queryParam("filterBy_monthValue", "{filterBy_monthValue}")
			        .queryParam("filterBy_yearValue", "{filterBy_yearValue}")
			        .encode()
			        .toUriString();

			Map<String, String> params = new HashMap<>();
			params.put("customerId", request.getCustomerId());
			params.put("filterBy_monthValue", request.getFilterByMonthValue());
			params.put("filterBy_yearValue", request.getFilterByYearValue());
	
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
						.exchange(urlTemplate, HttpMethod.GET, entity, String.class,params).getBody();
			
			DashboardSummaryDTO dashboardSummaryDTO = null;
			if(response_str != null) {
				ObjectMapper om = new ObjectMapper();
				try {
					dashboardSummaryDTO = om.readValue(response_str, DashboardSummaryDTO.class);
				} catch (JsonProcessingException e) {
					logger.error("JsonProcessingException :: {}", e.getMessage());
				}
				
				if(dashboardSummaryDTO.getData().getLeaders() != null) {
					logger.info(" Leaders entretd:: {}",dashboardSummaryDTO.getData().getInactiveCustomers());
				for(int i=0; i<dashboardSummaryDTO.getData().getLeaders().size();i++) {
					String url = commonService.getProfileImageUrlByCid(dashboardSummaryDTO.getData().getLeaders().get(i).getCid());
					dashboardSummaryDTO.getData().getLeaders().get(i).setLeaderImageUrl( url!=null ? url : "");
				}
					logger.info(" Leaders exited:: {}",dashboardSummaryDTO.getData().getLeaders());
				}
				
				if(dashboardSummaryDTO.getData().getInactiveCustomers() != null) {
						logger.info(" InactiveCustomers entretd:: {}",dashboardSummaryDTO.getData().getInactiveCustomers());
					for(int i=0; i<dashboardSummaryDTO.getData().getInactiveCustomers().size();i++) {
						String url = commonService.getProfileImageUrlByCid(dashboardSummaryDTO.getData().getInactiveCustomers().get(i).getCid());
						dashboardSummaryDTO.getData().getInactiveCustomers().get(i).setProfileImageUrl( url!=null ? url : "");
					}
						logger.info(" InactiveCustomers exited:: {}",dashboardSummaryDTO.getData().getInactiveCustomers());
				}
				return new ResponsePacket<Object>(dashboardSummaryDTO.getData(), dashboardSummaryDTO.getStatusCode() + "", dashboardSummaryDTO.getMessage());	
			}else {
				logger.warn("DashboardSummarySalseforce response is null");
				return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
			}	
		} catch (Exception e) {
			logger.error("DashboardSummary ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}
	public ResponsePacket<Object> getBusinessIncrease(PartnerClientRequest request) {
		logger.info("partnerClient Request Packet :: ");
		try {
			
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(partnerBusinessIncrease)
			        .queryParam("pageNo", "{pageNo}")
			        .queryParam("customerId", "{customerId}")
			        .queryParam("filterBy", "{filterBy}")
			        .queryParam("category", "{category}")
			        .encode()
			        .toUriString();

			Map<String, String> params = new HashMap<>();
			params.put("pageNo", request.getPageNo());
			params.put("customerId", request.getCustomerId());
			params.put("filterBy", request.getFilterBy());
			params.put("category", request.getCategory());
	
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			String response_str = restTemplate
						.exchange(urlTemplate, HttpMethod.GET, entity, String.class,params).getBody();
			logger.info(" BusinessIncrease response Packet {}",response_str);
			BusinessIncreaseDTO businessIncreaseDTO = null;
			if(response_str != null) {
				ObjectMapper om = new ObjectMapper();
				try {
					businessIncreaseDTO = om.readValue(response_str, BusinessIncreaseDTO.class);
				} catch (JsonProcessingException e) {
				 logger.error("JsonProcessingException :: {}", e.getMessage());
				}
				if(businessIncreaseDTO.getData().getIncrease() != null) {
					logger.info(" BusinessIncrease entretd:: {}",businessIncreaseDTO.getData().getIncrease());
					for(int i=0; i<businessIncreaseDTO.getData().getIncrease().size();i++) {
						
						String url = commonService.getProfileImageUrlByCid(businessIncreaseDTO.getData().getIncrease().get(i).getCustomerId());
						
						businessIncreaseDTO.getData().getIncrease().get(i).setImageUrl(url!=null ? url : "");
						
						String linkStatus = commonService.getLinkStatus(businessIncreaseDTO.getData().getIncrease().get(i).getCustomerId());
						businessIncreaseDTO.getData().getIncrease().get(i).setLinkStatus(linkStatus);
						
					}
						logger.info(" BusinessIncrease exited:: {}",businessIncreaseDTO.getData().getIncrease());
				}
				
				return new ResponsePacket<Object>(businessIncreaseDTO.getData(),businessIncreaseDTO.getStatusCode()+"",businessIncreaseDTO.getMessage());
			}else {
				logger.warn("BusinessIncrease Salseforce response is null");
				return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
			}
		}catch (Exception e) {
			logger.error("getBusinessIncrease ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
	@Override
	public ResponsePacket<Object> getPortfolioDetails(String cid) {
		logger.info("getPortfolioDetails Request Packet :: ");
		try {

			String urlTemplate = portfolioDetails.replace("cid",cid);
			
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			Object response_str = restTemplate
						.exchange(urlTemplate, HttpMethod.GET, entity, Object.class).getBody();
			logger.info(" getPortfolioDetails response Packet {}",response_str);
			if(response_str != null) {
				return new ResponsePacket<Object>(response_str,"200",MonexoConstant.SUCCESS);
			}else {
				logger.warn("getPortfolioDetails response is null");
				return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
			}
		} catch (Exception e) {
			logger.error("getPortfolioDetails ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
	@Override
	public ResponsePacket<Object> portfolioRiskDetails(String cid) {
		logger.info("portfolioRiskDetails Request Packet :: ");
		try {

			String urlTemplate = portfolioRiskDetails.replace("cid",cid);
			
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			Object response_str = restTemplate
						.exchange(urlTemplate, HttpMethod.GET, entity, Object.class).getBody();
			logger.info(" portfolioRiskDetails response Packet {}",response_str);
			if(response_str != null) {
				return new ResponsePacket<Object>(response_str,"200",MonexoConstant.SUCCESS);
			}else {
				logger.warn("portfolioRiskDetails response is null");
				return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
			}
		} catch (Exception e) {
			logger.error("portfolioRiskDetails ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
	
	
	public MonthlyInvesterUserDetails monthlyInvesterReportSF(String cid) {
		logger.info("monthlyInvesterReportSF Request Packet :: ");
		try {
			String urlTemplate = monthlyInvesterReport.replace("cid",cid);
			HttpEntity<CommonRequest> entity = new HttpEntity<CommonRequest>(headerComponent.getHttpHeader(getSalesForceToken()));
			
			MonthlyInvesterUserDetails monthlyInvesterUserDetails =  restTemplate.exchange(urlTemplate, HttpMethod.GET, entity, 
															MonthlyInvesterUserDetails.class).getBody();
			return monthlyInvesterUserDetails;
			
		} catch (Exception e) {
			logger.error("monthlyInvesterReportSF ::{} Error ::{} ", e.getMessage(), e);
		}
		return null;
	}
	
	@Override
	public ResponsePacket<Object> getDeleqDetails(String cid) {
		logger.info("getDeleqDetails Request Packet :: {} ", cid);
		String deleq = "0";
		try {	
			String response_str = userDetailRepository.getDeleqDetails(cid);
				if(response_str != null) {
					deleq = "1";
				}
				logger.info("Response cid :: {}, Deleq :: {} ",cid,deleq);	
				return new ResponsePacket<Object>(deleq,"200",MonexoConstant.SUCCESS);
			} catch (Exception e) {
			logger.error("getDeleqDetails ::{} Error ::{} ", e.getMessage(), e);
			return new ResponsePacket<Object>(null,"204",MonexoConstant.FAILED_TO_SAVE);
		}
	}

	
	
	
}
