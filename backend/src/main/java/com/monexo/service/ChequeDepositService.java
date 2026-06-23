package com.monexo.service;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.ChequeDeposit;
import com.monexo.repository.ChequeDepositRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.utility.S3ServiceFile;

@Service
public class ChequeDepositService {
	@Autowired
	private ChequeDepositRepository chequeDepositRepository;

	@Autowired
	S3ServiceFile s3Service;

	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;

	@Autowired
	SalesforceService salesforceService;
	@Autowired
	private UserDetailRepository userDetailRepository;

	private static final Logger logger = LogManager.getLogger(ChequeDepositService.class);

	public ResponsePacket<Object> store(MultipartFile file, String customerId, String chequeNnumber,String ip, int enterAmount) {
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		try {
			if (enterAmount < MonexoConstant.AMOUNT) {
				throw new Exception(MonexoConstant.PLEASE_ENTER_VALID_MORE_THEN_0);
			} else if (file.isEmpty()) {
				logger.info("File is Empty:: ");
				throw new Exception(MonexoConstant.FILE_IS_EMPTY);
			}
			if (!file.getContentType().equalsIgnoreCase(MonexoConstant.MP3)
					&& !file.getContentType().equalsIgnoreCase(MonexoConstant.MP4)) {

				String getcustomerid = userDetailRepository.getcustomerid(customerId);
				if (getcustomerid == null) {
					throw new Exception("Record Does Not Exist please Provide Customer Id");
				}
				ChequeDeposit chequeDeposit = chequeDepositRepository.findByCustomerId(customerId);
				if (chequeDeposit == null) {
					chequeDeposit = new ChequeDeposit();
				}

				chequeDeposit.setChequeNnumber(chequeNnumber);
				chequeDeposit.setCustomerId(customerId);

				String urlPath = customerId + "_" + chequeNnumber + "_" + file.getOriginalFilename();

//				try (OutputStream os = new FileOutputStream(urlPath)) {
//					os.write(file.getBytes());
//				}
				String s3filePath = s3Service.s3FileUpload(bucket, "chequeDeposit" + "/" + customerId, file, urlPath);

				chequeDeposit.setChequeUrl(s3filePath);
				chequeDeposit.setEnterAmount(enterAmount);
				chequeDeposit.setIp(ip);

				SalesForceResponsePacket sfResponse = salesforceService.pushChequeUpload(chequeDeposit);
				msg = sfResponse.getStatusMessage();
				code = sfResponse.getStatusCode();
				if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
					ChequeDeposit save = chequeDepositRepository.save(chequeDeposit);
					data = save;
					logger.info("DB saved ChequeDeposit ::::  ");
				}else {
					logger.info("Failed to save db DB saved ChequeDeposit ::::  ");
				}
			} else {
				msg = MonexoConstant.FILE_TYPE;
				code = "400";

			}
		} catch (Exception e) {
			logger.error("ChequeDepositService Error ::: " + e.getMessage(), e);
			msg = MonexoConstant.FAILED_TO_SAVE;
			code = "400";
		}
		
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("Response" + response);
		return response;

	}

	public ResponsePacket<Object> getChequedetails(String customerId) {
		ChequeDeposit findById = chequeDepositRepository.findByCustomerId(customerId);
		if (findById != null) {
			return new ResponsePacket<Object>(findById, MonexoConstant.statusCode.get("200"),
					MonexoConstant.DATA_SAVED);
		}

		return new ResponsePacket<Object>(findById, MonexoConstant.statusCode.get("204"),
				MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);

	}
}
