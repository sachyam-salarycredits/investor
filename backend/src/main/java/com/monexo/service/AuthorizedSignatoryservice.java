package com.monexo.service;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.AuthorizedSignatory;
import com.monexo.repository.AuthorizedSignatoryRepository;
import com.monexo.repository.UserDetailRepository;
import com.monexo.response.AuthorizedSignatoryResponse;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.utility.S3ServiceFile;

@Service
public class AuthorizedSignatoryservice {
	private static final Logger logger = LogManager.getLogger(AuthorizedSignatoryservice.class);


	@Autowired
	private AuthorizedSignatoryRepository authorizedSignatoryRepository;

	@Autowired
	private SalesforceService salesforceService;
	@Autowired
	S3ServiceFile s3Service;

	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;
	@Autowired
	private UserDetailRepository userDetailRepository;


	public ResponsePacket<Object> stores(MultipartFile file, String customerId, String authorizedSignatoryName,

			String aadharNumber, String date) throws ParseException, IOException {
		ResponsePacket<Object> response = new ResponsePacket<Object>();
		String msg = "";
		String code = "";
		Object data = null;
		
		AuthorizedSignatory authorizedSignatory = authorizedSignatoryRepository.findByCustomerId(customerId);
		String getcustomerid = userDetailRepository.getcustomerid(customerId);
		if (getcustomerid == null) {
			 return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.PLEASE_CHECK_THE_CUSTOMERID);
		}
		if(authorizedSignatory == null) {
			logger.info("AuthorizedSignatory :: {}",authorizedSignatory);

		authorizedSignatory = new AuthorizedSignatory();
		}
		authorizedSignatory.setCustomerId(customerId);
		authorizedSignatory.setAuthorizedSignatoryName(authorizedSignatoryName);
		authorizedSignatory.setAuthorizedSignatoryName(authorizedSignatoryName);
		SimpleDateFormat sdf = new SimpleDateFormat("dd-mm-yyyy");
		Date date1 = sdf.parse(date.toString());
		authorizedSignatory.setDate(date1);
		authorizedSignatory.setAadharNumber(aadharNumber);
		
		String fileName = "";
		if(file.getOriginalFilename()!=null) {
			fileName = file.getOriginalFilename().replace(" ", "");
		}

		String urlPath = customerId + "_" + date1.getTime() + "_" + fileName;
//		try (OutputStream os = new FileOutputStream(urlPath)) {
//			os.write(file.getBytes());
//		}
		String s3filePath = s3Service.s3FileUpload(bucket, "authorizedSignatory" + "/" + customerId, file, urlPath);
		authorizedSignatory.setFileUrl(s3filePath);
		SalesForceResponsePacket sfResponse = salesforceService.pushAuthorisedSignatory(authorizedSignatory);
		msg = sfResponse.getStatusMessage();
		code = sfResponse.getStatusCode();
		if (!TextUtils.isBlank(sfResponse.getStatusCode()) && sfResponse.getStatusCode().equals("200")) {
			AuthorizedSignatory save = authorizedSignatoryRepository.save(authorizedSignatory);
			AuthorizedSignatoryResponse authorizedSignatoryResponse = new AuthorizedSignatoryResponse(save.getAuthorizedSignatoryName(),save.getDate(),save.getAadharNumber(),save.getFileUrl());
            data = authorizedSignatoryResponse;			
			logger.info("authorizedSignatory save db ");
		}else {
			
			logger.info("Failed to save authorizedSignatory in DB ");
		}
		response = new ResponsePacket<Object>(data, code, msg);
		logger.info("AuthorizedSignatory stores Response {}", response);
		return response;
	}

	public ResponsePacket<Object> getauthorizedDetails(String customerId) throws Exception{
		AuthorizedSignatoryResponse authorizedSignatory = authorizedSignatoryRepository
				.getAuthorizedSignatoryBycustomerId(customerId);
		
		if (authorizedSignatory != null) {
			return new ResponsePacket<Object>(authorizedSignatory, MonexoConstant.statusCode.get("200"), MonexoConstant.DATA_SAVED);
		} 
		return new ResponsePacket<Object>(authorizedSignatory, MonexoConstant.statusCode.get("204"), MonexoConstant.CUSTOMERID_IS_NOT_PRESENT);

	}

}
