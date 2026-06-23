package com.monexo.serviceimpl;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.controller.MultipleSIPController;
import com.monexo.entity.MultipleSip;
import com.monexo.entity.SipToggle;
import com.monexo.repository.MultipleSipRepo;
import com.monexo.repository.SipNachRepository;
import com.monexo.repository.SipToggleRepository;
import com.monexo.response.MultipleSipResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.service.MultipleSipService;
import com.monexo.utility.S3ServiceFile;

@Service
public class MultipleSipServiceImpl implements MultipleSipService{
	
	@Autowired
	private MultipleSipRepo multipleSipRepo;
	
	@Autowired
	private SipToggleRepository sipToggleRepo;

	@Autowired
	private S3ServiceFile s3Service;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private SipNachRepository sipNachRepository;
	
	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;
	
	private static final Logger logger = LogManager.getLogger(MultipleSipServiceImpl.class);
	@Override
	public ResponsePacket<Object> multipleSipData(String customerId) {
		
		try {
			List<MultipleSip> mSip = multipleSipRepo.findbyCustomerId(customerId);
			if(mSip.isEmpty()) {
				logger.info("multipleSIpData is empty ::::");
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.NO_DATA_FOUND);
			}
			logger.info("multipleSipData -Sip db response :::"+mSip);
			List<SipToggle>  mSipToggle = sipToggleRepo.getListbyCustomerId(customerId);
			logger.info("multipleSipData -Sip toggle db response :::"+mSipToggle);
			List<MultipleSipResponse> res= new ArrayList<MultipleSipResponse>();
			Date tdyDate =new Date();
			String now = new SimpleDateFormat("yyyy-MM-dd").format(tdyDate);
			if(mSip.isEmpty()) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
			}
			for(MultipleSip ms: mSip) {
				logger.info("test Sip Status::::"+ms.getStatus());
				if(ms.getStatus().equals(MonexoConstant.SIP_SUBMITTED) || ms.getStatus().equals(MonexoConstant.SIP_MATURED)) {
					logger.info("test MultipleSip::::"+ms);
					for(SipToggle st :mSipToggle) {
						logger.info("test siptoggle::::"+st.getSipNum()+" = "+ms.getSipNum());
						if(st.getSipNum() != null) {
							if(st.getSipNum().equals(ms.getSipNum())) {
								MultipleSipResponse mSipRes = new MultipleSipResponse();
								logger.info("test SipEnable::::"+st.getSipEnable());
								mSipRes.setSipEnable(true);
								if(st.getSipEnable() != null) {
									mSipRes.setSipEnable(st.getSipEnable());
								}
								mSipRes.setAuthMode(st.getAuthMode());
								mSipRes.setSipType(st.getSipType());
								mSipRes.setCustomerId(ms.getCustomerId());
								mSipRes.setStartDate(ms.getStartDate().toString());
								mSipRes.setEndDate(ms.getEndDate().toString());
								mSipRes.setPresDate(ms.getPresDate());
								mSipRes.setSipAmount(ms.getSipAmount());
								mSipRes.setTenure(ms.getTenure());
								mSipRes.setSipNum(ms.getSipNum());
								if(!(st.getSipType() == null || st.getSipType().equalsIgnoreCase("Default"))) {
									int instlmntPaid = sipNachRepository.getInstallmentpaid(ms.getMndtId());
									mSipRes.setInstallmentsPaid(instlmntPaid);
								}else {
									mSipRes.setInstallmentsPaid(null);
								}
								
								Date startdate = new SimpleDateFormat("yyyy-MM-dd").parse(now);
								Period age = Period.between(commonService.convertToLocalDate(startdate), ms.getEndDate());
								int totalMonth = age.getMonths() + (12 * age.getYears());
								
								mSipRes.setTenureLeft(totalMonth);
								mSipRes.setStatus(ms.getStatus());
								if(totalMonth <= 0) {
									mSipRes.setStatus("Matured");
								}
								logger.info("mSipRes  ::::"+mSipRes);
								res.add(mSipRes);
								break;
							}
						}
						
					}
				}
			}
			logger.info("multiple SIP response ::::"+res);
			return new ResponsePacket<Object>(res, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("error at multipleSIpData :::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
	}
	
	public ResponsePacket<String> uploadNachResponse(MultipartFile nachExcel){
		logger.info("uploadNachResponse service implementation ::::");
		try {
			if(nachExcel.isEmpty()) {
				return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.FILE_IS_EMPTY);
			}
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			String date = LocalDate.now().format(dtf);
			String nachExcelurlPath = nachExcel.getOriginalFilename();
			String s3profileUrl = s3Service.s3FileUpload(bucket, "nachResponse", nachExcel,nachExcelurlPath);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch(Exception e) {
			logger.info("Error on uploading nach Excel :::"+e.getMessage(), e);
			return new ResponsePacket<String>(null, MonexoConstant.statusCode.get("400"), MonexoConstant.FAILED);
		}
		
	}
}
