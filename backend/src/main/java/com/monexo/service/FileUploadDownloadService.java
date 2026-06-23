package com.monexo.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.AppVersion;
import com.monexo.entity.FileForLocal;
import com.monexo.entity.FileUploads;
import com.monexo.repository.AppVersionRepository;
import com.monexo.repository.FileuploadRepository;
import com.monexo.repository.LocalFileRepository;
import com.monexo.response.ResponsePacket;
import com.monexo.utility.S3ServiceFile;

@Service
public class FileUploadDownloadService {
	private static final Logger logger = LogManager.getLogger(FileUploadDownloadService.class);

	@Autowired
	private FileuploadRepository fileuploadRepository;

	@Autowired
	private LocalFileRepository fileRepository;
	
	@Autowired
	private AppVersionRepository appVersionRepository;
	
	@Autowired
	S3ServiceFile s3Service;

	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;

	public ResponsePacket<Object> uploadfile(String customerId, MultipartFile file) throws IOException {
		ResponsePacket<Object> responseData = new ResponsePacket<Object>();
		FileUploads fileUploads = new FileUploads();
		fileUploads.setCustomerId(customerId);

		String profilePathurl = customerId + "_" + file.getOriginalFilename();
		File file1 = new File("src/main/resources/static/img/cheque/" + file);
		logger.info("File :: "+file1);

//		try (OutputStream os = new FileOutputStream(file1)) {
//			os.write(file.getBytes());
//			fileUploads.setUploadUrl(profilePathurl);
//		}

		FileUploads save = fileuploadRepository.save(fileUploads);
		if (save != null) {
			responseData.setStatusCode(MonexoConstant.statusCode.get("200"));
			responseData.setMessage(MonexoConstant.FILE_UPLOADED);
			responseData.setData(save);
		}

//		try (OutputStream os = new FileOutputStream(profilePathurl)) {
//			os.write(file.getBytes());
//		}
		// s3 file upload
		String s3filePath = s3Service.s3FileUpload(bucket, "UplodeFileDetails" + "/" + customerId, file, profilePathurl);

		//s3Service.s3BucketFileUpload(bucket + "/" + "UplodeFileDetails", customerId, profilePathurl);
		fileUploads.setUploadUrl(s3filePath);
		
		FileUploads save1 = fileuploadRepository.save(fileUploads);
		if (save1 != null) {
			responseData =  new ResponsePacket<Object>(save1, MonexoConstant.statusCode.get("200"), MonexoConstant.FILE_UPLOADED);
		}

		return responseData;
	}

	public ResponsePacket<Object> fileLocalUpload(MultipartFile file) throws IOException {
		FileForLocal fileUploads = new FileForLocal();
		String urlPath = file.getOriginalFilename();

		try (OutputStream os = new FileOutputStream(urlPath)) {
//			os.write(file.getBytes());

			// s3 file upload
			String s3filePath =s3Service.s3BucketFileUpload(bucket, "uploadFileAll", file, urlPath);
			fileUploads.setUploadUrltoAll(s3filePath);
			FileForLocal save = fileRepository.save(fileUploads);
			if (save != null) {
				return new ResponsePacket<Object>(save, MonexoConstant.statusCode.get("200"),  MonexoConstant.FILE_UPLOADED);
			}
			return new ResponsePacket<Object>(save, MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_SAVE);

		}
	}

	public ResponsePacket<Object> downloadUrl() {
		String url = fileRepository.getUrl();
		if (url != null) {
			logger.info(" download fileurl :: ");

			return new ResponsePacket<Object>(url,  MonexoConstant.statusCode.get("200"), MonexoConstant.FILE_DOWNLOADED);
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.NOFILES);
	}
	
	

}
