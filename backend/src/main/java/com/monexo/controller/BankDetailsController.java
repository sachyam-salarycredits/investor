package com.monexo.controller;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.helper.ExcelHelper;
import com.monexo.request.GetBankDetailsRequest;
import com.monexo.response.ResponseMessage;
import com.monexo.response.ResponsePacket;

@CrossOrigin
@RestController
public class BankDetailsController extends BaseController {

	private static final Logger logger = LogManager.getLogger(BankDetailsController.class);
	
	@PostMapping(path = "/getBankDetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> getBankDetails(@RequestBody GetBankDetailsRequest request) throws Exception {
		try {
			return this.service.getBankDetails(request);
		} catch (Exception e) {
			logger.error( "getBankDetails Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FAILED_TO_GET_DETAILS);
		}

	}

	@PostMapping(path = "/uploadBankDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ResponseMessage> uploadFile(@RequestParam("file") MultipartFile file) {
		String message = "";

		if (ExcelHelper.hasExcelFormat(file)) {
			try {
				this.service.save(file);

				message = "Uploaded the file successfully: " + file.getOriginalFilename();
				return ResponseEntity.status(HttpStatus.OK).body(new ResponseMessage(message));
			} catch (Exception e) {
				message = "Could not upload the file: " + file.getOriginalFilename() + "!";
				logger.error( "uploadFile Error ::: "+e.getMessage(),e);
				return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseMessage(message));
			}
		}

		message = "Please upload an excel file!";
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ResponseMessage(message));

	}
	
	@SuppressWarnings("unchecked")
	@PostMapping(path = "/uploadFileDetails", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> uploadFileinLocal(Authentication authentication,@RequestParam("file") MultipartFile file,
			@RequestParam("customerId") String customerId) throws IOException {
		try {
			Object authObj = commonService.getAuthCustomerId(authentication, customerId);
			if(authObj instanceof  ResponsePacket) {
				return (ResponsePacket<Object>)authObj;
			}
			customerId = (String)authObj;
			
			if(null == customerId) {
				return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.INVALID_CUSTOMER_ID);
			} 
			else if (file.isEmpty()) {
				return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("204"), MonexoConstant.FILE_IS_EMPTY);
			}
			else {
				return fileUploadDownloadService.uploadfile(customerId, file);
			}
		}
		catch (Exception e) {
			logger.error( "uploadFileinLocal Error ::: "+e.getMessage(),e);
			return new ResponsePacket<Object>(null,  MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
	}
	
	
	
	@PostMapping(path = "/uploadFileAll", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePacket<Object> uploadFileAll(@RequestParam("file") MultipartFile file) throws IOException {
		try {
			if (file.isEmpty()) {
				return new ResponsePacket<Object>(null,MonexoConstant.statusCode.get("204"), MonexoConstant.FILE_IS_EMPTY);
			}
			else {
				return fileUploadDownloadService.fileLocalUpload(file);
			}
		}
		catch (Exception e) {
			return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED);
		}
	}
	
	
	@GetMapping("/downloadFileUrl")
	public  ResponsePacket<Object> getFileUrl() {
		return fileUploadDownloadService.downloadUrl();
	}
	
}
