package com.monexo.utility;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;

@Service
public class S3ServiceFile {

	static Logger _LOGGER = LoggerFactory.getLogger(S3ServiceFile.class);

	@Autowired
	private AmazonS3 s3client;

	@Value("${cloud.aws.protocol}")
	private String protocol;
	
	@Value("${cloud.aws.awsdomain}")
	private String awsdomain;
	
	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;
	
	@Value("${cloud.aws.credentials.access-key}")
	private String awsId;

	@Value("${cloud.aws.credentials.secret-key}")
	private String awsKey;

	@Value("${cloud.aws.region.static}")
	private String region;
	
	

	public String s3BucketFileUpload(String bucket, String keyName, MultipartFile file,String partialFilePath) {
		String s3FilePath = protocol+"."+region+"."+awsdomain+"/"+bucket+"/"+keyName+"/"+partialFilePath;

		try {

			ObjectMetadata metadata = new ObjectMetadata();
			metadata.setContentLength(file.getSize());
			metadata.setContentType(file.getContentType());
			s3client.putObject(bucket, keyName+"/"+partialFilePath, file.getInputStream(), metadata);
			return s3FilePath;
		} catch (Exception e) {
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			String sStackTrace = sw.toString();
			_LOGGER.info("s3BucketFileUpload exception = " + sStackTrace);
		}
		_LOGGER.info("s3BucketFileUpload bucket = " + bucket + "keyName" + keyName);
		return null;
	}

	public String s3FileUpload(String bucket, String keyname, MultipartFile file,String partialFilePath) {
		String s3FilePath = protocol+"."+region+"."+awsdomain+"/"+bucket+"/"+keyname+"/"+partialFilePath;
		try {
			ObjectMetadata metadata = new ObjectMetadata();
			metadata.setContentLength(file.getSize());
			metadata.setContentType(file.getContentType());
			s3client.putObject(bucket, keyname+"/"+partialFilePath, file.getInputStream(), metadata);
			return s3FilePath;
		} catch (Exception e) {
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			String sStackTrace = sw.toString();
			_LOGGER.info("s3BucketFileUpload exception = " + sStackTrace + "  partialFilePath   = " + partialFilePath);
			return null;
		}
	//	_LOGGER.info("s3BucketFileUpload bucket = " + bucket + "keyName" + keyName + "  customerId   = " + customerId);
	}

	
	public Map<String, String> getDownloadURL(String bucket, String key, int expire) {
		Map<String, String> fileUrlData = new HashMap<>();
		String URL = null;
		try {
			java.util.Date expiration = new java.util.Date();
			long expTimeMillis = expiration.getTime();
			expTimeMillis += 1000 * 60 * expire;
			expiration.setTime(expTimeMillis);

			S3Object s3Object = s3client.getObject(bucket, key);
			GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucket, key)
					.withMethod(HttpMethod.GET).withExpiration(expiration);

			URL url = s3client.generatePresignedUrl(generatePresignedUrlRequest);

			URL = url.toString();

			fileUrlData.put("url", URL);
			fileUrlData.put("contentType", s3Object.getObjectMetadata().getContentType());
			if (s3Object != null) {
				s3Object.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		_LOGGER.info("getDownloadURL bucket = " + bucket + "key =" + key);
		return fileUrlData;
	}

	
	public Boolean s3BucketDeleteFile(String bucket, String keyName) {

		// Check before deletion.
		if (s3client.doesObjectExist(bucket, keyName)) {
			s3client.deleteObject(bucket, keyName);
			return true;
		} else
			return false;

	}
}
