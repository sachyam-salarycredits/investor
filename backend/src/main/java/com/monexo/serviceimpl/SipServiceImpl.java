package com.monexo.serviceimpl;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.controller.MoEngageController;
import com.monexo.dto.cm.request.CreateEmandateReq;
import com.monexo.dto.cm.request.RequestCM;
import com.monexo.dto.cm.resp.RespCreateMandate;
import com.monexo.dto.cs.request.MerchantCheckTxnStatusReq;
import com.monexo.dto.cs.request.RequestCS;
import com.monexo.dto.em.request.ExecuteEmandateReq;
import com.monexo.dto.em.request.RequestEM;
import com.monexo.dto.em.resp.RespExecuteMandate;
import com.monexo.dto.pdn.request.MerchantPreDebitNotificationReq;
import com.monexo.dto.pdn.request.RequestPDN;
import com.monexo.dto.pdn.resp.ResponsePDN;
import com.monexo.dto.vm.req.Frm;
import com.monexo.dto.vm.req.HdrFlds;
import com.monexo.dto.vm.req.MsgBdy;
import com.monexo.dto.vm.req.MsgHdr;
import com.monexo.dto.vm.req.RequestVPA;
import com.monexo.dto.vm.req.ValidateVPAReq;
import com.monexo.dto.vm.resp.RespVPA;
import com.monexo.enm.OrderStatus;
import com.monexo.enm.PaymentTableName;
import com.monexo.entity.BankDetails;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.MultipleSip;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.entity.SipToggle;
import com.monexo.entity.SipTypeData;
import com.monexo.entity.UPILog;
import com.monexo.entity.UpiStorageMandateData;
import com.monexo.entity.UserDetails;
import com.monexo.entity.sip.AccptncRsltSip;
import com.monexo.entity.sip.NachDebitSip;
import com.monexo.entity.sip.OrgnlMsgInfSip;
import com.monexo.entity.sip.ResponseSip;
import com.monexo.entity.sip.Sip;
import com.monexo.entity.sip.UndrlygAccptncDtlsSip;
import com.monexo.repository.BankDetailRepository;
import com.monexo.repository.BankDetailsSaveRepository;
import com.monexo.repository.MultipleSipRepo;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.SipToggleRepository;
import com.monexo.repository.SipTypeRepo;
import com.monexo.request.DeleteUserAPIRequest;
import com.monexo.repository.UPILogRepo;
import com.monexo.repository.UpiStorageMandateDataRepo;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.FlyyRequest;
import com.monexo.request.MoActions;
import com.monexo.request.MoEngageCreateRequest;
import com.monexo.request.MoEngageEventRequest;
import com.monexo.request.SipToggleReq;
import com.monexo.request.sip.SipReqeust;
import com.monexo.request.sip.UpiReqeust;
import com.monexo.response.BankAccountDetailsResponse;
import com.monexo.response.Dateresponce;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.SipResponse;
import com.monexo.service.BankDetailsSaveService;
import com.monexo.service.FlyyTriggerService;
import com.monexo.service.SalesforceService;
import com.monexo.service.SipService;
import com.utility.Constants;
import com.utility.HeaderComponent;

@Service
public class SipServiceImpl implements SipService {

	@Value("${sip.basic-auth.username.key}")
	private String testUserName;

	@Value("${sip.url.create}")
	private String createUrl;

	@Value("${sip.url.redirect.return-url}")
	private String sipRedirectReturnUrl;

	@Value("${sip.request.attribute.type}")
	private String sipType;

	@Value("${sip.request.attribute.debtor_account_type}")
	private String sipDebtorAccountType;

	@Value("${sip.request.attribute.frequency}")
	private String sipFrequency;

	@Value("${sip.request.attribute.category_code}")
	private String sipCategoryCode;

	@Value("${sip.request.attribute.creditor_agent_code}")
	private String sipCreditorAgentCode;

	@Value("${salesforce.apiurl.sipToggleSFUpdate}")
	private String sipToggleSFUpdate;

	@Autowired
	private FlyyTriggerService flyyTriggerService;

	@Autowired
	private EmailServiceImpl emailServiceImpl;

	@Autowired
	private CommonService commonService;
	/*
	 * @Value("${sip.request.attribute.for-test.debtor_agent_code}") private String
	 * sipDebtorAgentCode;
	 */

	@Value("${sip.request.attribute.creditor_utility_code}")
	private String sipCreditorUtilityCode;

	@Value("${sip.request.attribute.variant}")
	private String sipVariant;

	@Autowired
	private HeaderComponent headerComponent;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private SipRepository sipRepository;

	@Autowired
	SalesforceService salesforceService;
	@Autowired
	com.monexo.repository.BankDetailsSaveRepository bankDetailsSaveRepository;

	@Autowired
	private SalesForceStatusRespectToTableService salesForceStatusRespectToService;

	@Autowired
	private SalesForceStatusRespectToTableRepository salesForceStatusRespectToTableRepository;

	private static final Logger logger = LogManager.getLogger(SipServiceImpl.class);

	@Value("${bank-natch.chk_natch_url}")
	private String chkNatchURL;

	@Value("${bank-natch.natch_key}")
	private String natchKey;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private SipToggleRepository sipToggleRepository;


	@Autowired
	private IVEDServiceImpl iVEDServiceImpl;

	@Autowired
	private CommonUPI commonUPI;

	@Value("${authtwo.secretHexKey}")
	private String secretHexKey;

	@Value("${upiurl.vmURL}")
	private String vmURL;

	@Value("${upiurl.cmURL}")
	private String cmURL;

	@Value("${upiurl.exmURL}")
	private String exmURL;
	
	@Value("${upiurl.chkStatusURL}")
	private String chkStatusURL;
	
	@Value("${upiurl.preDebitNotiURL}")
	private String preDebitNotiURL;


	@Value("${upi.virAdd}")
	private String virAdd;
	
	@Value("${upi.frmId}")
	private String frmId;
	
	@Value("${upi.terminalID}")
	private String terminalID;
	
	@Value("${upi.mobileNo}")
	private String mobileNo;
	
	@Value("${upi.merchantID}")
	private String merchantID;
	
	@Value("${upi.payeeAddr}")
	private String payeeAddr;
	
	@Value("${upi.payeeAccNo}")
	private String payeeAccNo;
	
	@Value("${upi.mandateRemarks}")
	private String mandateRemarks;
		
	@Autowired
	private UpiStorageMandateDataRepo upiStorageMandateDataRepo;
	
	@Autowired
	private UPILogRepo upiLogRepo;
	
	@Autowired
	private MoEngageController moEngageController;
	
	@Autowired
	private MultipleSipRepo multipleSipRepo; 
	
	@Autowired
	private SipTypeRepo sipTypeRepo;

	@Override
	public Sip getSipDetailsByCustomerIdAndSourceId(SipReqeust sipReqeust) throws Exception {
		return sipRepository.getSipByCustomerId(sipReqeust.getCustomerId());
	}

	@Override
	public Sip saveSip(Sip sip, String customerId,boolean manual) throws Exception {

		try {
			sip.setCustomerRecordId(customerId);
			sip.getNach_debit().setCustomerRecordId(customerId);
			sip.getRedirect().setCustomerRecordId(customerId);
			NachDebitSip nachdebit = sip.getNach_debit();
			final String status = sip.getStatus();
			try {
				String date_first_collection = nachdebit.getDate_first_collection();
				String date_final_collection = nachdebit.getDate_final_collection();
				Date startdate = new SimpleDateFormat("yyyy-MM-dd").parse(date_first_collection);
				Date enddate = new SimpleDateFormat("yyyy-MM-dd").parse(date_final_collection);
				Period age = Period.between(commonService.convertToLocalDate(startdate), commonService.convertToLocalDate(enddate));
				int totalMonth = age.getMonths() + (12 * age.getYears());
				sip.setMonth_duration(totalMonth + "");
			} catch (Exception e) {
// TODO Auto-generated catch block
				e.printStackTrace();
			}

			ResponseSip responseSip = sip.getRedirect().getResponse();

			if (responseSip != null) {
				responseSip.setCustomerRecordId(customerId);
				if (responseSip.getMndtRejResp() != null) {
					responseSip.getMndtRejResp().setCustomerRecordId(customerId);
					if (responseSip.getMndtRejResp().getGrpHdr() != null) {
						responseSip.getMndtRejResp().getGrpHdr().setCustomerRecordId(customerId);
					}
					if (responseSip.getMndtRejResp().getOrgnlMsgInf() != null) {
						responseSip.getMndtRejResp().getOrgnlMsgInf().setCustomerRecordId(customerId);
					}
					if (responseSip.getMndtRejResp().getMndtErrorDtls() != null) {
						responseSip.getMndtRejResp().getMndtErrorDtls().setCustomerRecordId(customerId);
					}

				} else if (responseSip.getMndtAccptResp() != null) {
					responseSip.getMndtAccptResp().setCustomerRecordId(customerId);
					if (responseSip.getMndtAccptResp().getGrpHdr() != null) {
						responseSip.getMndtAccptResp().getGrpHdr().setCustomerRecordId(customerId);
					}
					UndrlygAccptncDtlsSip undrlygAccptncDtlsSip = responseSip.getMndtAccptResp()
							.getUndrlygAccptncDtls();
					if (undrlygAccptncDtlsSip != null) {
						undrlygAccptncDtlsSip.setCustomerRecordId(customerId);
						AccptncRsltSip accptncRsltSip = undrlygAccptncDtlsSip.getAccptncRslt();
						if (accptncRsltSip != null) {
							accptncRsltSip.setCustomerRecordId(customerId);
							if (accptncRsltSip.getRjctRsn() != null)
								accptncRsltSip.getRjctRsn().setCustomerRecordId(customerId);
							if (accptncRsltSip.getDBTR() != null)
								accptncRsltSip.getDBTR().setCustomerRecordId(customerId);
						}

						OrgnlMsgInfSip orgnlMsgInfSip = undrlygAccptncDtlsSip.getOrgnlMsgInf();
						if (orgnlMsgInfSip != null) {
							orgnlMsgInfSip.setCustomerRecordId(customerId);
						}
					}
				}
			}

			boolean b = false;

			SalesForceStatusRespectToTable salesForceStatusRespectToTable = salesForceStatusRespectToTableRepository
					.getByCustomerIdAndTableName(customerId, "SIP");
			if (salesForceStatusRespectToTable == null) {
				salesForceStatusRespectToTable = new SalesForceStatusRespectToTable();
			}
			salesForceStatusRespectToTable.setCustomerId(customerId);
			salesForceStatusRespectToTable.setPamymentTable(PaymentTableName.SIP.name());

			if (status.contains(OrderStatus.PENDING.name().toLowerCase()) || manual) {
				salesForceStatusRespectToTable.setPushMsg(OrderStatus.PENDING);
				salesForceStatusRespectToTable.setSalesforcePush(false);
			} else if (status.contains(MonexoConstant.SIP_SUBMITTED)) {
				salesForceStatusRespectToTable.setPushMsg(OrderStatus.SUCCESS);
				salesForceStatusRespectToTable.setSalesforcePush(true);
			}

			sip.setSalesForceStatusRespectToTable(salesForceStatusRespectToTable);

			try {
				sip.getNach_debit()
						.setAmount_maximum(sip.getNach_debit().getAmount_maximum() / MonexoConstant.SIP_CONVERT_AMT);
			} catch (Exception e) {
				logger.error(" :::::::::::::::Max Amout faild to devide by 100::::::::::::::::::::");
			}
			SipToggle sipToggle = sipToggleRepository.findByCustomerId(customerId);
			if(sipToggle != null && sipToggle.getPDate() !=null) {
				sip.setpDate(sipToggle.getPDate());
			}
			sipRepository.save(sip);

			// salesForce api
			try {
				final Sip sipData = sip;
				Runnable r = () -> {
					if (status.contains("submitted")) {
						logger.info("Sib submitted");
						SalesForceResponsePacket sfResponse = salesforceService.pushSip(sipData);
						if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
							salesForceStatusRespectToService.saveOrUpdate(customerId, true,
									PaymentTableName.SIP.name());
							//SIP submitted data save after SF update toggle data update
							SipToggleReq sipRequest = new SipToggleReq();
							sipRequest.setCustomerId(customerId);
							sipRequest.setSipFlag(true);
							if(sipData.getRedirect() != null && sipData.getRedirect().getAuth_mode() != null) {
								sipRequest.setAuthMode(sip.getRedirect().getAuth_mode());
							}else {
								sipRequest.setAuthMode(Constants.NETBANKING);
							}
							try {
								Object sipToggleData = sipToggleUpdate(sipRequest);
							} catch (Exception e1) {
								e1.printStackTrace();
							}
							if (b) {
								try {
									FlyyRequest flyyRequest = new FlyyRequest();
									flyyRequest.setExt_user_id(customerId);
									flyyRequest.setEvent_key("sip_completed");
									logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
									flyyTriggerService.flyyTrigger(flyyRequest);
								} catch (Exception e) {
									logger.error("Error for Flyy event trigger " + e.getMessage(), e);
									e.printStackTrace();
									// TODO: handle exception
								}
							}
							//for moEngage EVENT trigger
							Map<String, Object> map = new HashMap<String, Object>();
							try {
								map.put("sip_amount", sip.getNach_debit().getAmount_maximum());
								map.put("sip_tenure", sip.getMonth_duration());
								map.put("sip_debit_date", sipToggle.getPDate());
								map.put("sip_method", sipToggle.getAuthMode());
								logger.info("moEngage SIP attributes"+map);
								moEngageController.convertMOEvent(MonexoConstant.MOTYPE_EVENT, sipToggle.getCustomerId(),
														map, MonexoConstant.MOACTION_SIP);     
							}catch (Exception e) {
								logger.error("Error for Convert moEngage eventtrigger " + e.getMessage() + "  " + e);
							}
						}
					}
				};
				Thread t = new Thread(r);
				t.start();
			} catch (Exception e) {
				e.printStackTrace();
				logger.error("Error " + e.getMessage(), e);
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("SipServiceImpl Error ::: " + e.getMessage(), e);
			throw new Exception(MonexoConstant.FAILED_TO_SAVE);
		}
		return sip;
	}
	
	//for multiple sip
	@Override
	public Sip saveSipV2(Sip sip, String customerId,boolean manual) throws Exception {

		try {
			sip.setCustomerRecordId(customerId);
			sip.getNach_debit().setCustomerRecordId(customerId);
			sip.getRedirect().setCustomerRecordId(customerId);
			NachDebitSip nachdebit = sip.getNach_debit();
			final String status = sip.getStatus();
			try {
				String date_first_collection = nachdebit.getDate_first_collection();
				String date_final_collection = nachdebit.getDate_final_collection();
				Date startdate = new SimpleDateFormat("yyyy-MM-dd").parse(date_first_collection);
				Date enddate = new SimpleDateFormat("yyyy-MM-dd").parse(date_final_collection);
				Period age = Period.between(commonService.convertToLocalDate(startdate), commonService.convertToLocalDate(enddate));
				int totalMonth = age.getMonths() + (12 * age.getYears());
				sip.setMonth_duration(totalMonth + "");
			} catch (Exception e) {
// TODO Auto-generated catch block
				e.printStackTrace();
			}

			ResponseSip responseSip = sip.getRedirect().getResponse();

			if (responseSip != null) {
				responseSip.setCustomerRecordId(customerId);
				if (responseSip.getMndtRejResp() != null) {
					responseSip.getMndtRejResp().setCustomerRecordId(customerId);
					if (responseSip.getMndtRejResp().getGrpHdr() != null) {
						responseSip.getMndtRejResp().getGrpHdr().setCustomerRecordId(customerId);
					}
					if (responseSip.getMndtRejResp().getOrgnlMsgInf() != null) {
						responseSip.getMndtRejResp().getOrgnlMsgInf().setCustomerRecordId(customerId);
					}
					if (responseSip.getMndtRejResp().getMndtErrorDtls() != null) {
						responseSip.getMndtRejResp().getMndtErrorDtls().setCustomerRecordId(customerId);
					}

				} else if (responseSip.getMndtAccptResp() != null) {
					responseSip.getMndtAccptResp().setCustomerRecordId(customerId);
					if (responseSip.getMndtAccptResp().getGrpHdr() != null) {
						responseSip.getMndtAccptResp().getGrpHdr().setCustomerRecordId(customerId);
					}
					UndrlygAccptncDtlsSip undrlygAccptncDtlsSip = responseSip.getMndtAccptResp()
							.getUndrlygAccptncDtls();
					if (undrlygAccptncDtlsSip != null) {
						undrlygAccptncDtlsSip.setCustomerRecordId(customerId);
						AccptncRsltSip accptncRsltSip = undrlygAccptncDtlsSip.getAccptncRslt();
						if (accptncRsltSip != null) {
							accptncRsltSip.setCustomerRecordId(customerId);
							if (accptncRsltSip.getRjctRsn() != null)
								accptncRsltSip.getRjctRsn().setCustomerRecordId(customerId);
							if (accptncRsltSip.getDBTR() != null)
								accptncRsltSip.getDBTR().setCustomerRecordId(customerId);
						}

						OrgnlMsgInfSip orgnlMsgInfSip = undrlygAccptncDtlsSip.getOrgnlMsgInf();
						if (orgnlMsgInfSip != null) {
							orgnlMsgInfSip.setCustomerRecordId(customerId);
						}
					}
				}
			}

			boolean b = false;

			SalesForceStatusRespectToTable salesForceStatusRespectToTable = salesForceStatusRespectToTableRepository
					.getByCustomerIdAndTableName(customerId, "SIP");//need to add sipType
			if (salesForceStatusRespectToTable == null) {
				salesForceStatusRespectToTable = new SalesForceStatusRespectToTable();
			}
			salesForceStatusRespectToTable.setCustomerId(customerId);
			salesForceStatusRespectToTable.setPamymentTable(PaymentTableName.SIP.name());

			if (status.contains(OrderStatus.PENDING.name().toLowerCase()) || manual) {
				salesForceStatusRespectToTable.setPushMsg(OrderStatus.PENDING);
				salesForceStatusRespectToTable.setSalesforcePush(false);
			} else if (status.contains(MonexoConstant.SIP_SUBMITTED)) {
				salesForceStatusRespectToTable.setPushMsg(OrderStatus.SUCCESS);
				salesForceStatusRespectToTable.setSalesforcePush(true);
			}

			sip.setSalesForceStatusRespectToTable(salesForceStatusRespectToTable);

			try {
				sip.getNach_debit()
						.setAmount_maximum(sip.getNach_debit().getAmount_maximum() / MonexoConstant.SIP_CONVERT_AMT);
			} catch (Exception e) {
				logger.error(" :::::::::::::::Max Amout faild to devide by 100::::::::::::::::::::");
			}
//			SipToggle sipToggle = sipToggleRepository.findByCustomerId(customerId);
			////trail nd err
			SipToggle sipToggle = sipToggleRepository.findBySipNum(customerId, sip.getSipNum());
			if(sipToggle != null && sipToggle.getPDate() !=null) {
				sip.setpDate(sipToggle.getPDate());
			}
			sipRepository.save(sip);
			
			////trail nd err
			String siptype = null;
			if (status.contains(MonexoConstant.SIP_SUBMITTED)) {
				logger.info("sip.getSipNum:::::"+sip.getSipNum());
				List<MultipleSip> multipleSipList = multipleSipRepo.getListbySipType(sip.getCustomerRecordId(), sip.getSipType());
				logger.info("sipToggle res from db ::::"+multipleSipList);
				siptype = sip.getSipType();
				if(multipleSipList.size() > 0) {
					siptype = String.format(sip.getSipType()+"-"+"%02d",multipleSipList.size());
				}
//				SipToggle sipToggle = sipToggleRepository.findBySipNum(sip.getCustomerRecordId(), sip.getSipNum());
				sipToggle.setSipType(siptype);
				sipToggleRepository.save(sipToggle);
			}
//			int sipCount = multipleSipRepo.getSipCount(customerId);
//			String sipNum = String.format("S"+"%02d", sipCount);
			
			MultipleSip mSip =multipleSipRepo.findbySipNum(customerId, sip.getSipNum());
			logger.info("MultipleSip :::::"+mSip);
			if(mSip != null) {
				mSip.setStatus(status);
				mSip.setBank_account(sip.getBank_account());
				mSip.setClient_secret(sip.getClient_secret());
				mSip.setCustomer(sip.getCustomer());
				mSip.setMandate(sip.getMandate());
				mSip.setSipId(sip.getId());
				mSip.setSipType(siptype);
				logger.info("siptype ::::"+siptype);
//				mSip.setSipNum(sipNum);
				if (status.contains(MonexoConstant.SIP_SUBMITTED)) {
					OrgnlMsgInfSip ominfSip=sip.getRedirect().getResponse().getMndtAccptResp().getUndrlygAccptncDtls().getOrgnlMsgInf();
					mSip.setMndtId(ominfSip.getMndtId());
					mSip.setMndtReqId(ominfSip.getMndtReqId());
					mSip.setNPCI_RefMsgId(ominfSip.getNPCI_RefMsgId());
				}
				multipleSipRepo.save(mSip);
			}
			sip.setSipNum(mSip.getSipNum());
			sip.setSipType(siptype);
			// salesForce api
			try {
				final Sip sipData = sip;
				Runnable r = () -> {
					if (status.contains(MonexoConstant.SIP_SUBMITTED)) {
						logger.info("Sib submitted");
						SalesForceResponsePacket sfResponse = salesforceService.pushSip(sipData);
						if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
							salesForceStatusRespectToService.saveOrUpdate(customerId, true,
									PaymentTableName.SIP.name());
							//SIP submitted data save after SF update toggle data update
							SipToggleReq sipRequest = new SipToggleReq();
							sipRequest.setCustomerId(customerId);
							sipRequest.setSipFlag(true);
							sipRequest.setSipNum(mSip.getSipNum());
							sipRequest.setSipType(sipData.getSipType());
							if(sipData.getRedirect() != null && sipData.getRedirect().getAuth_mode() != null) {
								sipRequest.setAuthMode(sip.getRedirect().getAuth_mode());
							}else {
								sipRequest.setAuthMode(Constants.NETBANKING);
							}
							try {
								Object sipToggleData = sipToggleUpdateV2(sipRequest);
							} catch (Exception e1) {
								e1.printStackTrace();
							}
							if (b) {
								try {
									FlyyRequest flyyRequest = new FlyyRequest();
									flyyRequest.setExt_user_id(customerId);
									flyyRequest.setEvent_key("sip_completed");
									logger.info("Event Trigger for Flyy: " + flyyRequest.getEvent_key());
									flyyTriggerService.flyyTrigger(flyyRequest);
								} catch (Exception e) {
									logger.error("Error for Flyy event trigger " + e.getMessage(), e);
									e.printStackTrace();
									// TODO: handle exception
								}
							}
							//for moEngage EVENT trigger
							Map<String, Object> map = new HashMap<String, Object>();
							try {
								map.put("sip_amount", sip.getNach_debit().getAmount_maximum());
								map.put("sip_tenure", sip.getMonth_duration());
								map.put("sip_debit_date", sip.getpDate());
								map.put("sip_method", mSip.getAuthMode());
								map.put("sip_type", sip.getSipType());
								logger.info("moEngage SIP attributes"+map);
								moEngageController.convertMOEvent(MonexoConstant.MOTYPE_EVENT, sip.getCustomerRecordId(),
														map, MonexoConstant.MOACTION_SIP);     
							}catch (Exception e) {
								logger.error("Error for Convert moEngage eventtrigger " + e.getMessage() + "  " + e);
							}
						}
					}
				};
				Thread t = new Thread(r);
				t.start();
			} catch (Exception e) {
				e.printStackTrace();
				logger.error("Error " + e.getMessage(), e);
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("SipServiceImpl Error ::: " + e.getMessage(), e);
			throw new Exception(MonexoConstant.FAILED_TO_SAVE);
		}
		return sip;
	}

	@Override
	public Sip createLotasPay(SipReqeust sipRequest) throws Exception {
		try {
			logger.info("Sip Create UI request ::: " + sipRequest);
			JSONObject sipRequestJson = new JSONObject();
			JSONObject redirect = new JSONObject();
			if(sipRequest.getAuth_mode() != null && sipRequest.getAuth_mode().equalsIgnoreCase(Constants.DEBIT_CARD))  
				redirect.put(Constants.AUTH_MODE, Constants.DEBIT_CARD);
			else
				redirect.put(Constants.AUTH_MODE, Constants.NETBANKING);
			redirect.put(Constants.return_url, sipRedirectReturnUrl);
			sipRequestJson.put(Constants.redirect, redirect);
			JSONObject nachDebit = new JSONObject();
			sipRequestJson.put(sipType, nachDebit);
			int month = sipRequest.getMonth_duration();
			SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.DATE, 1);
			Date dateFirtCollection = calendar.getTime();
			String date_first_collection = format1.format(dateFirtCollection);
			calendar.add(Calendar.MONTH, month);
			Date dateFinalCollection = calendar.getTime();
			String date_final_collection = format1.format(dateFinalCollection);
			sipRequestJson.put(Constants.type, sipType);
			nachDebit.put(Constants.amount_maximum, sipRequest.getAmount_maximum() * MonexoConstant.SIP_CONVERT_AMT);
			nachDebit.put(Constants.debtor_account_name, sipRequest.getDebtor_account_name());
			nachDebit.put(Constants.debtor_account_number, sipRequest.getDebtor_account_number());
			nachDebit.put(Constants.debtor_agent_code, sipRequest.getDebtor_agent_code());
//			nachDebit.put(Constants.debtor_email, sipRequest.getDebtor_email());
			nachDebit.put(Constants.reference1, sipRequest.getCustomerId());
			nachDebit.put(Constants.debtor_account_type, sipDebtorAccountType);
			nachDebit.put(Constants.frequency, sipFrequency);
			nachDebit.put(Constants.category_code, sipCategoryCode);
			nachDebit.put(Constants.creditor_agent_code, sipCreditorAgentCode);
			nachDebit.put(Constants.creditor_utility_code, sipCreditorUtilityCode);
			nachDebit.put(Constants.variant, sipVariant);
			nachDebit.put(Constants.date_first_collection, date_first_collection);
			nachDebit.put(Constants.date_final_collection, date_final_collection);
			logger.info("Sip Create Complete Request :: " + sipRequestJson.toString());
			HttpEntity<String> entity = new HttpEntity<String>(sipRequestJson.toString(),
					headerComponent.getHttpHeaderForBasicAuth(testUserName, ""));
			System.out.println("*******************************");
			System.out.println(testUserName);
			System.out.println(entity);
			System.out.println("*******************************");
			String response = restTemplate.exchange(createUrl, HttpMethod.POST, entity, String.class).getBody();
			Gson gson = new Gson();
			Sip sip = gson.fromJson(response, Sip.class);
			logger.info("createSip Response from salesforce :::: " + sip);
			commonService.saveApiLogs("createSip",sipRequest.getCustomerId(), true,"pass");
			
			if(sipRequest.getPresdatevalue() != 0) {
				sip.setpDate(sipRequest.getPresdatevalue());
				SipToggle sipToggle = sipToggleRepository.findByCustomerId(sipRequest.getCustomerId());
				
				if(sipToggle == null) {
					sipToggle = new SipToggle();
				}
				sipToggle.setCustomerId(sipRequest.getCustomerId());
				sipToggle.setPDate(sipRequest.getPresdatevalue());
				sipToggleRepository.save(sipToggle);
			}
			
			
			return sip;
		} catch (Exception e) {
			commonService.saveApiLogs("createSip",sipRequest.getCustomerId(), false,"SipServiceImpl " + e.getMessage());
			logger.error("SipServiceImpl Error ::: " + e.getMessage(), e);
			if (e.getMessage().contains("Wait 5 minutes")) {
				throw new Exception(MonexoConstant.SAME_EMAIL_ADDRESS_HIT_MSG);
			}
			try {
				Map<String, Object> templateObject = new HashMap<>();
				if (e.getMessage().contains("Source Unavailable") || e.getMessage().contains("Gateway Timed Out")
						|| e.getMessage().contains("UNAVAILABLE") || e.getMessage().contains("Insufficient Credits")
						|| e.getMessage().contains("Unauthorized Access")) {
					String message = "Lotuspay service is down. User will not be able to do e-mandate. Please connect with lotuspay.";
					templateObject.put("customerName", sipRequest.getDebtor_account_name());
					templateObject.put("message", message);
					String[] to = sipRequest.getDebtor_email().split(","); 
					emailServiceImpl.sendServerDownMail( templateObject,to);
				}
			}
			catch (Exception ex) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}
			if (e.getMessage().contains("400")) {
				BankDetailsSave bank = bankDetailsSaveRepository.findByCustomerId(sipRequest.getCustomerId());
				String bankName = "Your Bank";
				if (bank != null && bank.getBankName() != null) {
					bankName = bank.getBankName();
				}
				throw new Exception(bankName + " is not enabled for e-Mandate.");
			}
			throw new Exception(MonexoConstant.FAILED_TO_SAVE);
		}
	}
	
	//for multiple sip
	@Override
	public Sip createLotasPayV2(SipReqeust sipRequest) throws Exception {
		try {

			logger.info("Sip Create UI request ::: " + sipRequest);
			JSONObject sipRequestJson = new JSONObject();
			JSONObject redirect = new JSONObject();
			if(sipRequest.getAuth_mode() != null && sipRequest.getAuth_mode().equalsIgnoreCase(Constants.DEBIT_CARD))  
				redirect.put(Constants.AUTH_MODE, Constants.DEBIT_CARD);
			else
				redirect.put(Constants.AUTH_MODE, Constants.NETBANKING);

			redirect.put(Constants.return_url, sipRedirectReturnUrl);

			sipRequestJson.put(Constants.redirect, redirect);
			JSONObject nachDebit = new JSONObject();
			sipRequestJson.put(sipType, nachDebit);
			int month = sipRequest.getMonth_duration();

			SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.DATE, 1);
			Date dateFirtCollection = calendar.getTime();
			String date_first_collection = format1.format(dateFirtCollection);
			calendar.add(Calendar.MONTH, month);
			Date dateFinalCollection = calendar.getTime();
			String date_final_collection = format1.format(dateFinalCollection);
			sipRequestJson.put(Constants.type, sipType);

			nachDebit.put(Constants.amount_maximum, sipRequest.getAmount_maximum() * MonexoConstant.SIP_CONVERT_AMT);
			nachDebit.put(Constants.debtor_account_name, sipRequest.getDebtor_account_name());
			nachDebit.put(Constants.debtor_account_number, sipRequest.getDebtor_account_number());
			nachDebit.put(Constants.debtor_agent_code, sipRequest.getDebtor_agent_code());
//			nachDebit.put(Constants.debtor_email, sipRequest.getDebtor_email());
			nachDebit.put(Constants.reference1, sipRequest.getCustomerId());
			nachDebit.put(Constants.debtor_account_type, sipDebtorAccountType);
			nachDebit.put(Constants.frequency, sipFrequency);
			nachDebit.put(Constants.category_code, sipCategoryCode);
			nachDebit.put(Constants.creditor_agent_code, sipCreditorAgentCode);
			nachDebit.put(Constants.creditor_utility_code, sipCreditorUtilityCode);
			nachDebit.put(Constants.variant, sipVariant);
			nachDebit.put(Constants.date_first_collection, date_first_collection);
			nachDebit.put(Constants.date_final_collection, date_final_collection);

			logger.info("Sip Create Complete Request :: " + sipRequestJson.toString());
			HttpEntity<String> entity = new HttpEntity<String>(sipRequestJson.toString(),
					headerComponent.getHttpHeaderForBasicAuth(testUserName, ""));
			System.out.println("*******************************");
			System.out.println(testUserName);
			System.out.println(entity);
			System.out.println("*******************************");
			String response = restTemplate.exchange(createUrl, HttpMethod.POST, entity, String.class).getBody();
			Gson gson = new Gson();
			Sip sip = gson.fromJson(response, Sip.class);
			logger.info("createSip Response from salesforce :::: " + sip);
			commonService.saveApiLogs("createSip",sipRequest.getCustomerId(), true,"pass");
			
			List<String> sipTypes = sipTypeRepo.getSiptype(); 
			if(!sipTypes.contains(sipRequest.getSipType())) {
				SipTypeData std = new SipTypeData();
				std.setSipType(sipRequest.getSipType());
				std.setEnabled(false);
				sipTypeRepo.save(std);
			}
			
			String siptype = sipRequest.getSipType();
			LocalDate stDate = LocalDate.parse(date_first_collection);
			LocalDate endDate = LocalDate.parse(date_final_collection);
			sip.setStartDate(java.sql.Date.valueOf(date_first_collection));
			sip.setEndDate(java.sql.Date.valueOf(date_final_collection));
			if(sipRequest.getPresdatevalue() != 0) {
				sip.setpDate(sipRequest.getPresdatevalue());
//				SipToggle sipToggle = sipToggleRepository.findByCustomerId(sipRequest.getCustomerId());
				
				//trail nd err
//				List<SipToggle> sipToggleList = sipToggleRepository.getListbySipType(sipRequest.getCustomerId(), sipRequest.getSipType());
//				logger.info("sipToggle res from db ::::"+sipToggleList);
//				if(sipToggleList.size() > 0) {
//					siptype = sipRequest.getSipType()+sipToggleList.size();
//				}
//				SipToggle sipToggle = new SipToggle();
//				sipToggle.setCustomerId(sipRequest.getCustomerId());
//				sipToggle.setPDate(sipRequest.getPresdatevalue());
//				sipToggle.setSipType(siptype);
//				sipToggleRepository.save(sipToggle);
			}
			int sipCount = multipleSipRepo.getSipCount(sipRequest.getCustomerId());
			String sipNum = String.format("S"+"%02d", sipCount);
			SipToggle sipToggle = new SipToggle();
			sipToggle.setCustomerId(sipRequest.getCustomerId());
			sipToggle.setPDate(sipRequest.getPresdatevalue());
			sipToggle.setSipNum(sipNum);
			sipToggleRepository.save(sipToggle);
			
			MultipleSip multipleSip = new MultipleSip();
			
			multipleSip.setAuthMode(sipRequest.getAuth_mode());
			multipleSip.setCustomerId(sipRequest.getCustomerId());
			multipleSip.setStartDate(stDate);
			multipleSip.setEndDate(endDate);
			multipleSip.setPresDate(sipRequest.getPresdatevalue());
			multipleSip.setSipAmount(sipRequest.getAmount_maximum());
//			multipleSip.setSipType(siptype);
//			logger.info("SipType create sip"+multipleSip.getSipType());
			multipleSip.setTenure(sipRequest.getMonth_duration());
			multipleSip.setSipNum(sipNum);
			
			multipleSipRepo.save(multipleSip);

			sip.setSipType(siptype);
			sip.setSipNum(sipNum);
			return sip;

		} catch (Exception e) {
			commonService.saveApiLogs("createSip",sipRequest.getCustomerId(), false,"SipServiceImpl " + e.getMessage());
			logger.error("SipServiceImpl Error ::: " + e.getMessage(), e);

			if (e.getMessage().contains("Wait 5 minutes")) {
				throw new Exception(MonexoConstant.SAME_EMAIL_ADDRESS_HIT_MSG);
			}

			try {
				Map<String, Object> templateObject = new HashMap<>();

				if (e.getMessage().contains("Source Unavailable") || e.getMessage().contains("Gateway Timed Out")
						|| e.getMessage().contains("UNAVAILABLE") || e.getMessage().contains("Insufficient Credits")
						|| e.getMessage().contains("Unauthorized Access")) {

					String message = "Lotuspay service is down. User will not be able to do e-mandate. Please connect with lotuspay.";

					templateObject.put("customerName", sipRequest.getDebtor_account_name());
					templateObject.put("message", message);
					String[] to = sipRequest.getDebtor_email().split(","); 
					emailServiceImpl.sendServerDownMail( templateObject,to);

				}
			}

			catch (Exception ex) {
				logger.error("Error while sending mail " + ex.getMessage(), ex);
			}

			if (e.getMessage().contains("400")) {
				BankDetailsSave bank = bankDetailsSaveRepository.findByCustomerId(sipRequest.getCustomerId());
				String bankName = "Your Bank";
				if (bank != null && bank.getBankName() != null) {
					bankName = bank.getBankName();
				}
				throw new Exception(bankName + " is not enabled for e-Mandate.");
			}
			throw new Exception(MonexoConstant.FAILED_TO_SAVE);
		}
	}

	@Override
	public ResponsePacket<Object> GetSipData(String customerId) throws Exception {

		ResponsePacket<Object> data = new ResponsePacket<Object>();
		Dateresponce findByCustomerId = sipRepository.findByCustomerId(customerId);
		try {
			if (customerId == null || findByCustomerId == null) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			}
			try {
				String date_first_collection = findByCustomerId.getDate_first_collection();
				String date_final_collection = findByCustomerId.getDate_final_collection();
				Date startdate = new SimpleDateFormat("yyyy-MM-dd").parse(date_first_collection);
				Date enddate = new SimpleDateFormat("yyyy-MM-dd").parse(date_final_collection);
				Period age = Period.between(commonService.convertToLocalDate(startdate), commonService.convertToLocalDate(enddate));
				int totalMonth = age.getMonths() + (12 * age.getYears());

				sipRepository.updatemonthduretaion(customerId, totalMonth + "");
			} catch (Exception e) {
// TODO Auto-generated catch block
				e.printStackTrace();
			}

			SipResponse sipData = sipRepository.getSipData(customerId);

			SipToggle sipToggle = sipToggleRepository.findByCustomerId(customerId);
			
			Sip sip = sipRepository.getSipByCustomerId(customerId);
			

			if (sipData != null) {
				if(sipToggle == null) {
					sipData.setSipFlag(true);
				}else {
					sipData.setSipFlag(sipToggle.getSipEnable());
				}
				if(sip.getRedirect() != null && sip.getRedirect().getAuth_mode() != null) {
					sipData.setAuthMode(sip.getRedirect().getAuth_mode());
				}else {
					sipData.setAuthMode(Constants.NETBANKING);
				}
				if(sip.getpDate() != null) {
					sipData.setPresdatevalue(sip.getpDate().toString());
				}else {
					sipData.setPresdatevalue(null);
				}
				data.setData(sipData);
				data.setMessage(MonexoConstant.DATA_RETRIEVED_SUCCESSFULLY);
				data.setStatusCode(MonexoConstant.statusCode.get("200"));

			} else {
				data.setMessage(MonexoConstant.DATA_NOT_RETRIEVED);
				data.setStatusCode(MonexoConstant.statusCode.get("400"));
			}
		} catch (Exception e) {

			data.setMessage(MonexoConstant.PLEASE_ENTER_THE_VALID_CUSTOMERID);
			logger.error("SipServiceImpl Error ::: " + e.getMessage(), e);
		}
		return data;
	}

	@Override
	public ResponsePacket<Object> getBankDetailsByCid(String request) {
		try {
			logger.info("Request ::::{}", request);
			BankDetailsSave bankDetail = this.bankDetailsSaveRepository.findByCustomerId(request);
			String url = null;
			if (bankDetail != null) {
				logger.info("bankDetail ::::{} ", bankDetail);

				if (bankDetail.getIfscCode() != null && bankDetail.getIfscCode().length() != 0) {
					logger.info("BanckCode ::::{} ", bankDetail.getIfscCode().substring(0, 4));
					url = chkNatchURL.replace("bankCode", bankDetail.getIfscCode().substring(0, 4));
					}
					else
						throw new Exception("IFSC_Code is not available for cid "+ request);

				HttpEntity<String> entity = new HttpEntity<String>(
						headerComponent.getHttpHeaderForBasicAuth(natchKey, ""));
				Object response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class).getBody();
				logger.info("response ::::{} ", response);
				return new ResponsePacket<Object>(response, MonexoConstant.statusCode.get("200"),
						MonexoConstant.SUCCESS);
			} else {
				throw new Exception("bank_save_details is not available");
			}
		} catch (Exception e) {
			logger.error("Error :::: " + e.getMessage());
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.FAILED_TO_GET_DETAILS);
		}
	}
	@Override
	public ResponsePacket<Object> sipToggleUpdate(SipToggleReq sipRequest) throws Exception {
		
		SipToggle sipToggle = sipToggleRepository.findByCustomerId(sipRequest.getCustomerId());
		Sip sip = sipRepository.getSipByCustomerId(sipRequest.getCustomerId());
		
		if(sipToggle == null) {
			sipToggle = new SipToggle();
		}
		sipToggle.setCustomerId(sipRequest.getCustomerId());
		sipToggle.setSipEnable(sipRequest.isSipFlag());
		sipToggle.setAuthMode(sipRequest.getAuthMode());
		Map <String ,Object> siptoggleUpdate = new LinkedHashMap<String ,Object>();
		siptoggleUpdate.put("customerRecordId", sipRequest.getCustomerId());
		siptoggleUpdate.put("sip", sipRequest.isSipFlag());
		
		try {
			HttpEntity<Map <String ,Object>> entity = new HttpEntity<Map <String ,Object>>(
					siptoggleUpdate, headerComponent.getHttpHeader(commonService.getSalesfToken()));
			String response_str = restTemplate
					.exchange(sipToggleSFUpdate, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			if(response.getStatusCode().equalsIgnoreCase("200")) {
				sipToggleRepository.save(sipToggle);
				
				//for moEngage USER trigger
				Map<String, Object> map = new HashMap<String, Object>();
				try {
					map.put("sip_status", sipToggle.getSipEnable());
					moEngageController.convertMOCreate(MonexoConstant.MOTYPE_CUSTOMER, sipToggle.getCustomerId(), map);
				}catch (Exception e) {
					logger.error("Error for moEngage User_Attribute " + e.getMessage() + "  " + e);
				}
			}
			return new ResponsePacket<Object>(response, MonexoConstant.statusCode.get("200"),
					MonexoConstant.SUCCESS);
		}
		catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.FAILED);
		}
		
	}
	//for multiple sip
	@Override
	public ResponsePacket<Object> sipToggleUpdateV2(SipToggleReq sipRequest) throws Exception {
		
		SipToggle sipToggle = sipToggleRepository.findBySipNum(sipRequest.getCustomerId(), sipRequest.getSipNum());
		//Sip sip = sipRepository.getSipByCustomerId(sipRequest.getCustomerId());
		if(sipRequest.getSipNum() == null) {
			MultipleSip mSip = multipleSipRepo.findbySipNum(sipRequest.getCustomerId(), sipRequest.getSipNum());
			sipRequest.setSipNum(mSip.getSipNum());
		}
		if(sipToggle == null) {
			sipToggle = new SipToggle();
		}
		sipToggle.setCustomerId(sipRequest.getCustomerId());
		sipToggle.setSipEnable(sipRequest.isSipFlag());
		sipToggle.setAuthMode(sipRequest.getAuthMode());
		sipToggle.setSipType(sipRequest.getSipType());
		Map <String ,Object> siptoggleUpdate = new LinkedHashMap<String ,Object>();
		siptoggleUpdate.put("customerRecordId", sipRequest.getCustomerId());
		siptoggleUpdate.put("sip", sipRequest.isSipFlag());
		siptoggleUpdate.put("sipType", sipRequest.getSipType());
		siptoggleUpdate.put("sipNum", sipRequest.getSipNum());
		try {
			HttpEntity<Map <String ,Object>> entity = new HttpEntity<Map <String ,Object>>(
					siptoggleUpdate, headerComponent.getHttpHeader(commonService.getSalesfToken()));
			String response_str = restTemplate
					.exchange(sipToggleSFUpdate, HttpMethod.POST, entity, String.class).getBody();
			SalesForceResponsePacket response = new Gson().fromJson(response_str, SalesForceResponsePacket.class);
			if(response.getStatusCode().equalsIgnoreCase("200")) {
				sipToggleRepository.save(sipToggle);
				
				//for moEngage USER trigger
				Map<String, Object> map = new HashMap<String, Object>();
				try {
					map.put("sip_"+sipRequest.getSipType(), sipToggle.getSipEnable());
					moEngageController.convertMOCreate(MonexoConstant.MOTYPE_CUSTOMER, sipToggle.getCustomerId(), map);
				}catch (Exception e) {
					logger.error("Error for moEngage User_Attribute " + e.getMessage() + "  " + e);
				}
			}
			return new ResponsePacket<Object>(response, MonexoConstant.statusCode.get("200"),
					MonexoConstant.SUCCESS);
		}
		catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
					MonexoConstant.FAILED);
		}
		
	}
	
	@Override
	public ResponsePacket<Object> validateMandate(UpiReqeust request) {
		
		logger.info("UpiRequest request::::{} ", request);
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		BankDetailsSave userBankDetails = null;
		try {
			user = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (null == user) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.INVALID_CUSTOMER_ID);
			}
				
				timestamp = commonUPI.getTimeStamp();
				uniqueTxnId = commonUPI.getUnqTxnNo(user.getCustomerId());
				HdrFlds hdrFlds = new HdrFlds();
				hdrFlds.setMsgId(uniqueTxnId);
				hdrFlds.setCnvId(uniqueTxnId);
				hdrFlds.setTimestamp(timestamp);
				Frm frm = new Frm();
				frm.setId(frmId);

				MsgHdr msgHdr = new MsgHdr();
				msgHdr.setHdrFlds(hdrFlds);
				msgHdr.setFrm(frm);

				MsgBdy msgBdy = new MsgBdy();
				msgBdy.setTxnId(uniqueTxnId);
				msgBdy.setTimeStamp(timestamp);
				msgBdy.setTerminalID(terminalID);
				msgBdy.setSubMerchantID("");
				msgBdy.setPayerVirAddr(virAdd);
				msgBdy.setVirAdd(request.getCustVirAdd());
				msgBdy.setOperationName(MonexoConstant.MERCHANTVALIDATEVPA);
				msgBdy.setMobileNo(mobileNo);
				msgBdy.setMerchantID(merchantID);
				msgBdy.setDeviceID(MonexoConstant.DEVICE);
				msgBdy.setChannel(MonexoConstant.CHANNEL);
				msgBdy.setAppVersion(MonexoConstant.APPVESRION);

				ValidateVPAReq validateVPAReq = new ValidateVPAReq();
				validateVPAReq.setMsgHdr(msgHdr);
				validateVPAReq.setMsgBdy(msgBdy);
				RequestVPA vpa = new RequestVPA();
				vpa.setValidateVPAReq(validateVPAReq);

				logger.info("validateVPAReq enc -->::::{} ", new Gson().toJson(vpa));
				String encryptedPayload = iVEDServiceImpl.encrypt(new Gson().toJson(vpa), secretHexKey);
				logger.info("encrypted_Payload-->::::{} ", encryptedPayload);
	
				HttpEntity<String> entity = new HttpEntity<String>(encryptedPayload, commonUPI.getMonexoHeader());
				restTemplate.getMessageConverters().add(commonUPI.getMappingJackson2HttpMessageConverter());

				String response = restTemplate.exchange(vmURL, HttpMethod.POST, entity, String.class).getBody();
				logger.info("response-->::::{} ", response);
				
				String dycrptData = iVEDServiceImpl.decrypt(response, secretHexKey);
				logger.info("dycrpt_Payload-->::::{}",dycrptData);
				
				RespVPA respVPA = new Gson().fromJson(dycrptData, RespVPA.class);
				logger.info("respVPA-->::::{}",respVPA);
				UPILog log =	upiLogRepo.getLogByCid(request.getCustomerId());
				com.monexo.dto.vm.resp.MsgBdy msgbdy =null;
				com.monexo.dto.vm.resp.MsgHdr msghdr =respVPA.getValidateVPAResp().getMsgHdr();
				
				if(	respVPA != null && msghdr.getRslt().equalsIgnoreCase(MonexoConstant.OK)) {
					
					msgbdy = respVPA.getValidateVPAResp().getMsgBdy();
					
					if((msgbdy.getResCode().equals("000") || msgbdy.getResCode().equals("00")) &&
								msgbdy.getResDesc().equals("Approved")) {
						
						userBankDetails = this.bankDetailsSaveRepository.
						 								getByCid(request.getCustomerId());
						
						logger.info("upi name--> "+msgbdy.getVerifiedName());
						logger.info("saved bank name--> "+userBankDetails.getAcountHolderName());
						
						boolean nameMatch = true;//commonUPI.getNameMatcher(msgbdy.getVerifiedName(),userBankDetails.getAcountHolderName());
					 	if(userBankDetails != null ) {
				 			if(userBankDetails.getIfscCode().equals(msgbdy.getIFSC()) && nameMatch){
				 				//what to save in database
				 				if(log != null) {
				 					log.setVpaManId("1");
				 				}else {
				 					log =new UPILog();
				 					log.setCustomerId(request.getCustomerId());
				 					log.setVpaManId("1");
				 				}
				 				upiLogRepo.save(log);
				 				//commonService.saveApiLogs("ValidateMandate", request.getCustomerId(), true, "pass");
				 				return new ResponsePacket<Object>(msgbdy, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);		
				 			}else {
								return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
										MonexoConstant.NAME_MATCH_FAIL);
							}
						}
					}
				}else {
						return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.INVALID_UPI);
				}
			} catch (Exception e) {
				logger.info("validateMandate-->::::{}",e.getMessage());
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.VALIDATE_FAILED);
		}
		return null;
	}

	@Override
	public ResponsePacket<Object> createMandate(UpiReqeust request) {
		
		logger.info("CreateMandate request::::{} ", request);
		
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		
		try {
			user = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (null == user) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			} else {
				timestamp = commonUPI.getTimeStamp();
				uniqueTxnId = commonUPI.getUnqTxnNo(user.getCustomerId());

				com.monexo.dto.cm.request.HdrFlds hdrFlds = new com.monexo.dto.cm.request.HdrFlds();
				hdrFlds.setMsgId(uniqueTxnId);
				hdrFlds.setCnvId(uniqueTxnId);
				hdrFlds.setTimestamp(timestamp);

				com.monexo.dto.cm.request.Frm frm = new com.monexo.dto.cm.request.Frm();
				frm.setId(frmId);

				com.monexo.dto.cm.request.MsgHdr msgHdr = new com.monexo.dto.cm.request.MsgHdr();
				msgHdr.setHdrFlds(hdrFlds);
				msgHdr.setFrm(frm);

				com.monexo.dto.cm.request.MsgBdy msgBdy = new com.monexo.dto.cm.request.MsgBdy();
				msgBdy.setValidityStart(request.getStartDate());// todays date
				msgBdy.setValidityEnd(request.getEndDate()); // one month date
				msgBdy.setUMN("");
				msgBdy.setTxnId(uniqueTxnId);
				msgBdy.setTimeStamp(timestamp);
				msgBdy.setTerminalID(terminalID); 
				msgBdy.setSubMerchantID(MonexoConstant.EMPTYSTRING); 
				msgBdy.setShareToPayee(MonexoConstant.Y); 
				msgBdy.setRuleValue(MonexoConstant.EMPTYSTRING);
				msgBdy.setRuleType(MonexoConstant.EMPTYSTRING);
				msgBdy.setRevokable(MonexoConstant.Y);
				msgBdy.setRefURL(MonexoConstant.REFURL);
				msgBdy.setRefCategory(MonexoConstant.ZEROZERO);
				msgBdy.setQRTxnRefID(MonexoConstant.EMPTYSTRING);
				msgBdy.setQRTxnID(MonexoConstant.EMPTYSTRING);
				msgBdy.setPurposeCode(MonexoConstant.ONEFOUR); 
				msgBdy.setPIN(MonexoConstant.EMPTYSTRING);
				msgBdy.setPayerAddr(request.getCustVirAdd()); 
				msgBdy.setPayeeAddr(virAdd);
				msgBdy.setPayeeAccNo(payeeAccNo);
				msgBdy.setOperationName(MonexoConstant.MANDATE);
				msgBdy.setMobileNo(mobileNo);
				msgBdy.setMerchantID(merchantID);
				msgBdy.setMandateRemarks(mandateRemarks);
				msgBdy.setMandateOperation(MonexoConstant.CREATE);
				msgBdy.setMandateName("IDFMF-1235");
				msgBdy.setMandateCreatedAs(MonexoConstant.PAYEE);
				msgBdy.setLocation(MonexoConstant.INDIA);
				msgBdy.setIpAddress(MonexoConstant.IPADDRESS);
				msgBdy.setInitiationMode(MonexoConstant.ZEROZERO);
				msgBdy.setGeocode(MonexoConstant.GEOCODE);// empty
				msgBdy.setFrequencyPattern(MonexoConstant.ASPRESENTED);// empty
				msgBdy.setDeviceOS(MonexoConstant.NA);
				msgBdy.setDeviceID(MonexoConstant.DEVICE);
				msgBdy.setDataKI(MonexoConstant.EMPTYSTRING);
				msgBdy.setDataCode(MonexoConstant.EMPTYSTRING);
				msgBdy.setCredType(MonexoConstant.EMPTYSTRING);
				msgBdy.setChannel(MonexoConstant.CHANNEL);
				msgBdy.setBlockFund(MonexoConstant.N);
				msgBdy.setAppName(MonexoConstant.APPNAME);
				msgBdy.setAmountRule(MonexoConstant.MAX);
				msgBdy.setAmount(request.getAmount());

				CreateEmandateReq createEmandateReq = new CreateEmandateReq();
				createEmandateReq.setMsgHdr(msgHdr);
				createEmandateReq.setMsgBdy(msgBdy);

				RequestCM cm = new RequestCM();
				cm.setCreateEmandateReq(createEmandateReq);

				logger.info("validateVPAReq enc -->:::::{}" , new Gson().toJson(cm));
				String encryptedPayload = null;
				try {
					encryptedPayload = iVEDServiceImpl.encrypt(new Gson().toJson(cm), secretHexKey);
				} catch (Exception e) {
					logger.info("Exception --> " , e.getMessage());
				}
				logger.info("encryptedPayload-->:::::{} " , encryptedPayload);

				HttpEntity<String> entity = new HttpEntity<String>(encryptedPayload, commonUPI.getMonexoHeader());
				restTemplate.getMessageConverters().add(commonUPI.getMappingJackson2HttpMessageConverter());

				String response = restTemplate.exchange(cmURL, HttpMethod.POST, entity, String.class).getBody();
				logger.info("CreateMandate response-->:::::{} " , response);
				String dycrptData = iVEDServiceImpl.decrypt(response, secretHexKey);
				logger.info("encryptedPayload-->:::::{} " , dycrptData);
				
				RespCreateMandate respCreateMandate = new Gson().fromJson(dycrptData, RespCreateMandate.class);
				if(	respCreateMandate != null 
						&& respCreateMandate.getCreateEmandateResp().getMsgHdr().getRslt().equalsIgnoreCase(MonexoConstant.OK)) {
						
					if((respCreateMandate.getCreateEmandateResp().getMsgBdy().getResCode().equals("000") || 
							respCreateMandate.getCreateEmandateResp().getMsgBdy().getResCode().equals("00")) &&
								respCreateMandate.getCreateEmandateResp().getMsgBdy().getResDesc().equals("Approved")) {
						
		 				UPILog log =	upiLogRepo.getLogByCid(request.getCustomerId());
		 				if(log != null) {
		 					log.setCreateManId("1");
		 				}else {
		 					log =new UPILog();
		 					log.setCustomerId(request.getCustomerId());
		 					log.setCreateManId("1");
		 				}
		 				upiLogRepo.save(log);
		 				int presDate = request.getPresDate();
		 				int notifyDate = presDate - 2;
						UpiStorageMandateData upidata = new UpiStorageMandateData();
						upidata.setCustomerId(request.getCustomerId());
						upidata.setTxnId(respCreateMandate.getCreateEmandateResp().getMsgBdy().getTxnId());
						upidata.setTxnrefid(respCreateMandate.getCreateEmandateResp().getMsgBdy().getTxnRefId());
						upidata.setCustRefId(respCreateMandate.getCreateEmandateResp().getMsgBdy().getCustRefId());
						
						String start_date=request.getStartDate();
						DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						LocalDate st_date = LocalDate.parse(start_date, formatter);
						
						int st_day =st_date.getDayOfMonth();
						
						int daysBetween=presDate-st_day;
						LocalDate presStartDate = st_date;
						if(daysBetween < 3) {
							presStartDate = st_date.plusMonths(1);
						} 
						presStartDate=presStartDate.plusDays(daysBetween);
						logger.info("nextpresdate"+presStartDate);
						
						String endDateStr = request.getEndDate();
						logger.info("endDateStr execute"+endDateStr);
						LocalDate endDate = LocalDate.parse(endDateStr, formatter);  //format string into localDate 
						LocalDate presEndDate=endDate.plusDays(daysBetween);
						if(daysBetween > 2) {
							presEndDate=presEndDate.plusMonths(-1);
						}
						
						upidata.setValidityStart(presStartDate);
						upidata.setValidityEnd(presEndDate);
						upidata.setPresentationOn(presDate);
						upidata.setNotificationDate(notifyDate);
						upiStorageMandateDataRepo.save(upidata);
						return new ResponsePacket<Object>(respCreateMandate, MonexoConstant.statusCode.get("200"),
								"Details Saved success fully");
					}
				}
				logger.info("Save --->{} ", respCreateMandate);
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
						"Details Saved success fully");
				
			}
		} catch (Exception e) {
				logger.info("--->{} ", e.getMessage());
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),
						"Error Please Check Log");
		}

	}

	@Override
	public ResponsePacket<Object> executeMandate(UpiStorageMandateData request) {
		logger.info("ExecuteMandate request::::{} ", request);
		
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		UpiStorageMandateData upidata = null;
		Calendar calendar = Calendar.getInstance();
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyy HH:mm");
		String e1 = sdf.format(calendar.getTime());
		calendar.add(Calendar.MINUTE, 120);
		String e2 = sdf.format(calendar.getTime());
		String expdate = e1+"|"+e2;
		try {
			user = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (null == user) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			} else {

				timestamp = commonUPI.getTimeStamp();
				uniqueTxnId = commonUPI.getUnqTxnNo(user.getCustomerId());
				
				
				upidata = upiStorageMandateDataRepo.getUserByCustomerId(request.getCustomerId());

				com.monexo.dto.em.request.HdrFlds hdrFlds = new com.monexo.dto.em.request.HdrFlds();
				hdrFlds.setMsgId(uniqueTxnId);// uniq
				hdrFlds.setCnvId(uniqueTxnId + 1);// alwys uniq
				hdrFlds.setTimestamp(timestamp);

				com.monexo.dto.em.request.Frm frm = new com.monexo.dto.em.request.Frm();
				frm.setId(frmId);

				com.monexo.dto.em.request.MsgHdr msgHdr = new com.monexo.dto.em.request.MsgHdr();
				msgHdr.setHdrFlds(hdrFlds);
				msgHdr.setFrm(frm);

				com.monexo.dto.em.request.MsgBdy msgBdy = new com.monexo.dto.em.request.MsgBdy();
				msgBdy.setUMN(upidata.getUmn());
				msgBdy.setTxnRefId(upidata.getCustRefId());
				msgBdy.setTxnId(uniqueTxnId);
				msgBdy.setTimeStamp(timestamp);
				msgBdy.setTerminalID(terminalID);
				msgBdy.setSubMerchantID("");
				msgBdy.setRemarks(mandateRemarks);
				msgBdy.setRefURL("");
				msgBdy.setPayerVirAddr(upidata.getUmn());//request.getCustVirAdd() request.getPayerVirAddr()
				msgBdy.setPayeeVirAdd(virAdd);
				msgBdy.setPayeeTransferType(MonexoConstant.VIR);
				msgBdy.setPayeeAccNo(payeeAccNo);
				msgBdy.setOperationName("ExecuteMandate");
				msgBdy.setMobileNo(mobileNo);
				msgBdy.setMerchantID(merchantID);
				msgBdy.setMerchantCredential("null");
				msgBdy.setLocation(MonexoConstant.INDIA);
				msgBdy.setIpAddress(MonexoConstant.IPADDRESS);
				msgBdy.setHMAC("");
				msgBdy.setGeoCode(MonexoConstant.GEOCODE);
				msgBdy.setExpdate(expdate);// which date //end date
				msgBdy.setDevType(MonexoConstant.WEB);
				msgBdy.setDeviceOS(MonexoConstant.WEB);
				msgBdy.setDeviceID(MonexoConstant.DEVICE);
				msgBdy.setDevCapability(MonexoConstant.THOUSAND);
				msgBdy.setChannel(MonexoConstant.CHANNEL);
				msgBdy.setAppVersion(MonexoConstant.APPVESRION);
				msgBdy.setAppName(MonexoConstant.APPNAME);
				msgBdy.setAmount(request.getAmount()); // amount should be in decimal format

				ExecuteEmandateReq emandateReq = new ExecuteEmandateReq();
				emandateReq.setMsgHdr(msgHdr);
				emandateReq.setMsgBdy(msgBdy);

				RequestEM em = new RequestEM();
				em.setExecuteEmandateReq(emandateReq);

				logger.info("validateVPAReq enc::::{} ", new Gson().toJson(em));
				String encryptedPayload = null;
				encryptedPayload = iVEDServiceImpl.encrypt(new Gson().toJson(em), secretHexKey);
				logger.info("encryptedPayload::::{} " , encryptedPayload);

				HttpEntity<String> entity = new HttpEntity<String>(encryptedPayload, commonUPI.getMonexoHeader());
				restTemplate.getMessageConverters().add(commonUPI.getMappingJackson2HttpMessageConverter());

				String response = restTemplate.exchange(exmURL, HttpMethod.POST, entity, String.class).getBody();
				logger.info("ExecuteMandate response::::{} " , response);
				String dycrptData = iVEDServiceImpl.decrypt(response, secretHexKey);
				
				logger.info("encryptedPayload::::{} " , dycrptData);
				RespExecuteMandate respExecuteMandate = new Gson().fromJson(dycrptData, RespExecuteMandate.class);
				
				logger.info("RespExecuteMandate::::{} " , respExecuteMandate);
			}
		
		} catch (Exception e) {
			logger.info("Exception ::::{}",e.getMessage());
		}
		return null;
	}

	@Override
	public ResponsePacket<Object> checkMandateStatus(UpiReqeust request) {
		
		logger.info("CheckMandateStatus request::::{} ", request);
		
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		try {
			user = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (null == user) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			} else {

				timestamp = commonUPI.getTimeStamp();
				uniqueTxnId = commonUPI.getUnqTxnNo(user.getCustomerId());

				com.monexo.dto.cs.request.HdrFlds hdrFlds = new com.monexo.dto.cs.request.HdrFlds();
				hdrFlds.setMsgId(uniqueTxnId);
				hdrFlds.setCnvId(uniqueTxnId + 1);// alwys uniq
				hdrFlds.setTimestamp(timestamp);

				com.monexo.dto.cs.request.Frm frm = new com.monexo.dto.cs.request.Frm();
				frm.setId(frmId);

				com.monexo.dto.cs.request.MsgHdr msgHdr = new com.monexo.dto.cs.request.MsgHdr();
				msgHdr.setHdrFlds(hdrFlds);
				msgHdr.setFrm(frm);

				com.monexo.dto.cs.request.MsgBdy msgBdy = new com.monexo.dto.cs.request.MsgBdy();
				msgBdy.setTxnId(uniqueTxnId);
				msgBdy.setTimeStamp(timestamp);
				msgBdy.setTerminalID(terminalID);
				msgBdy.setSubMerchantID("");
				msgBdy.setOrgTxnId(uniqueTxnId);
				msgBdy.setOperationName("MerchantCheckTxnStatus");
				msgBdy.setMobileNo(mobileNo);
				msgBdy.setMerchantID(merchantID);
				msgBdy.setDeviceID("DEVICE0000");
				msgBdy.setChannel("07");
				msgBdy.setAppVersion("1.0.0");

				MerchantCheckTxnStatusReq checkTxnStatusReq = new MerchantCheckTxnStatusReq();
				checkTxnStatusReq.setMsgHdr(msgHdr);
				checkTxnStatusReq.setMsgBdy(msgBdy);

				RequestCS cs = new RequestCS();
				cs.setMerchantCheckTxnStatusReq(checkTxnStatusReq);

				logger.info("checkMandateStatus enc::::{} " , new Gson().toJson(cs));
				
				String encryptedPayload = null;
				try {
					encryptedPayload = iVEDServiceImpl.encrypt(new Gson().toJson(cs), secretHexKey);
				} catch (Exception e) {
					logger.info("checkMandateStatus enc::::{} " , new Gson().toJson(cs));
				}
				logger.info("checkMandateStatus encryptedPayload--> " + encryptedPayload);

				HttpEntity<String> entity = new HttpEntity<String>(encryptedPayload, commonUPI.getMonexoHeader());
				restTemplate.getMessageConverters().add(commonUPI.getMappingJackson2HttpMessageConverter());

				String response = restTemplate.exchange(chkStatusURL, HttpMethod.POST, entity, String.class).getBody();
				logger.info("response::::{} " , encryptedPayload);
				
				String dycrptData = iVEDServiceImpl.decrypt(response, secretHexKey);
				logger.info("dycrptData::::{} " , dycrptData);
				
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	
	@Override
	public ResponsePacket<Object> predebitNotification(UpiStorageMandateData request) {
	
		logger.info("PredebitNotification UI request::::{} ", request);
		
		String uniqueTxnId = null;
		String timestamp = null;
		UserDetails user = null;
		UpiStorageMandateData upidata = null;
		try {
			user = userDetailRepository.findByCustomerId(request.getCustomerId());
			if (null == user) {
				throw new Exception(MonexoConstant.INVALID_CUSTOMER_ID);
			} else {

				timestamp = commonUPI.getTimeStamp();
				uniqueTxnId = commonUPI.getUnqTxnNo(user.getCustomerId());
				
				upidata = upiStorageMandateDataRepo.getUserByCustomerId(request.getCustomerId());
				
				MerchantPreDebitNotificationReq merchantPreDebitNotificationReq= new MerchantPreDebitNotificationReq(); 
				merchantPreDebitNotificationReq.setOperationName(MonexoConstant.PREDEBITOP);
				merchantPreDebitNotificationReq.setTxnId(uniqueTxnId);
				merchantPreDebitNotificationReq.setMobileNo(mobileNo);
				merchantPreDebitNotificationReq.setDeviceOS(MonexoConstant.WEB);
				merchantPreDebitNotificationReq.setDeviceIp(MonexoConstant.IPADDRESS);
				merchantPreDebitNotificationReq.setMandateName("Credit Card Payment");
				merchantPreDebitNotificationReq.setDeviceAppName(MonexoConstant.APPNAME);
				merchantPreDebitNotificationReq.setDeviceType(MonexoConstant.WEB);
				merchantPreDebitNotificationReq.setDeviceLocation(MonexoConstant.CHENNAI);
				merchantPreDebitNotificationReq.setDeviceCapability(MonexoConstant.THOUSAND);
				merchantPreDebitNotificationReq.setDeviceId(MonexoConstant.DEVICE);
				merchantPreDebitNotificationReq.setGeoCode(MonexoConstant.GEOCODE);
				merchantPreDebitNotificationReq.setUniqueMandateNumber(upidata.getUmn());
				merchantPreDebitNotificationReq.setAmount(request.getAmount());
				merchantPreDebitNotificationReq.setPayeeVirtualAddress(virAdd);
				merchantPreDebitNotificationReq.setChannel(MonexoConstant.CHANNEL);
				merchantPreDebitNotificationReq.setSeqNumber("");
				merchantPreDebitNotificationReq.setAppVersion(MonexoConstant.APPVESRION);
				merchantPreDebitNotificationReq.setTimeStamp(timestamp);
				merchantPreDebitNotificationReq.setMerchantId(merchantID);
				merchantPreDebitNotificationReq.setSubMerchantId("");
				merchantPreDebitNotificationReq.setTerminalId(terminalID);
				
				RequestPDN requestPDN = new RequestPDN();
				requestPDN.setMerchantPreDebitNotificationReq(merchantPreDebitNotificationReq);
				logger.info("predebitNotification enc --> " + new Gson().toJson(requestPDN));
				String encryptedPayload = null;
				try {
					encryptedPayload = iVEDServiceImpl.encrypt(new Gson().toJson(requestPDN), secretHexKey);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				logger.info("PredebitNotification encryptedPayload::::{} ", encryptedPayload);
				HttpEntity<String> entity = new HttpEntity<String>(encryptedPayload, commonUPI.getMonexoHeader());
				restTemplate.getMessageConverters().add(commonUPI.getMappingJackson2HttpMessageConverter());

				String response = restTemplate.exchange(preDebitNotiURL, HttpMethod.POST, entity, String.class).getBody();
				logger.info("Response::::{} ", response);
				
				
				String dycrptData = iVEDServiceImpl.decrypt(response, secretHexKey);
				logger.info("predebitNotification dycrptData::::{} " , dycrptData);
				
				ResponsePDN responsePDN = new Gson().fromJson(dycrptData,ResponsePDN.class);
				logger.info("responsePDN::::{}", responsePDN);
			}
		} catch (Exception e) {
			logger.info("Exception::::{} ", e.getMessage());
		}
		return null;
	}
	
	@Override
	public ResponsePacket<Object> cancelSipWithToggle(UpiReqeust request) {
		
		logger.info("CancelSipWithToggle request::::{} ", request);
		
		try {
			
		}catch(Exception e) {
			
		}
		
		return null;
	}

	public boolean getNameMatch(String nameBankApi,String nameDbBank) {
		
		logger.info("getNameMatch request::::{},{} ", nameBankApi, nameDbBank);
		
		try {
			
		}catch(Exception e) {
			
		}
		
		return true;
	}
}