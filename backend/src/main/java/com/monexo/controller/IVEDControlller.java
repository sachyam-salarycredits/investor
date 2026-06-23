package com.monexo.controller;

//import java.io.UnsupportedEncodingException;
//import java.util.Arrays;
//import java.security.InvalidAlgorithmParameterException;
//import java.security.InvalidKeyException;
//import java.security.NoSuchAlgorithmException;
//import java.util.Base64;
//
//import javax.crypto.BadPaddingException;
//import javax.crypto.Cipher;
//import javax.crypto.IllegalBlockSizeException;
//import javax.crypto.NoSuchPaddingException;
//import javax.crypto.spec.IvParameterSpec;
//import javax.crypto.spec.SecretKeySpec;

//import org.apache.commons.codec.binary.Hex;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
//import java.security.SecureRandom;

import com.monexo.config.MonexoConstant;
import com.monexo.request.IVEDRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.serviceimpl.IVEDServiceImpl;


@RestController
public class IVEDControlller {

	private static final Logger logger = LogManager.getLogger(IVEDControlller.class);
	
	@Autowired
	IVEDServiceImpl iVEDServiceImpl;
		

	@PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public  ResponsePacket<Object>  encrypt(@RequestBody IVEDRequest request){
		
		logger.info("IVControlller ::Encrypt Reqeust Packet = {} ", request);
		
		try {
			 String encryptedPayload = iVEDServiceImpl.encrypt(request.getDataToEncrypt(), request.getSecretHexKey());
			 if(encryptedPayload.isEmpty()) {
				 logger.info("Encryption is empty: {}", encryptedPayload);
				 return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
			 }
		     return new ResponsePacket<Object>(encryptedPayload, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch (Exception e) {
			logger.info("Encrypt Error ::  {}",e.getMessage());
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
		
//		logger.info("IVControlller ::Encrypt Reqeust Packet = {} ", request);
//		IvParameterSpec ivSpec;
//		SecretKeySpec skeySpec;
//		Cipher cipher;
//		String encryptedPayload = "";
//		try {
//			encryptedPayload="";
//			//decoding the Hexadecimal IV to bytes
//			byte[] hexIvBytes = Hex.decodeHex(request.getHexIv().toCharArray());
//			if(hexIvBytes.length==16) {
//				ivSpec = new IvParameterSpec(hexIvBytes);
//			}
//			else {	
//				logger.info("Exception Encrypt :: Invalid IV Length , Must be 16 Bytes");
//				throw new Exception("Invalid IV Length , Must be 16 Bytes");
//			}
//			//decoding the Hexadecimal key to bytes 
//			byte[] secretKeyHexbytes = Hex.decodeHex(request.getSecretHexKey().toCharArray());
//			//creating secret key spec
//			if(secretKeyHexbytes.length==32 || secretKeyHexbytes.length ==24 || secretKeyHexbytes.length ==16) {
//				skeySpec = new SecretKeySpec(secretKeyHexbytes, "AES");
//			}
//			else {
//				logger.info("Exception Encrypt :: Invalid Key Length, Must be 16/24/32 bytes");
//				throw new Exception("Invalid Key Length, Must be 16/24/32 bytes");
//			}
//			cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
//			// Initialize the Cipher
//			cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivSpec);
//			byte[] encryptedBytes = cipher.doFinal(request.getDataToEncrypt().toString().getBytes());
//			// encdoing the payload in Base64
//			encryptedPayload = Base64.getEncoder().encodeToString(encryptedBytes);
//			
//			return new ResponsePacket<Object>(encryptedPayload, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
//
//		}  catch (NoSuchAlgorithmException exc) {
//			logger.info("Encrypt NoSuchAlgorithmException  {}",exc.getMessage());
//		} catch (NoSuchPaddingException exc) {
//			logger.info("Encrypt NoSuchPaddingException  {}",exc.getMessage());
//		} catch (InvalidKeyException exc) {
//			logger.info("Encrypt InvalidKeyException  {}",exc.getMessage());
//		} catch (InvalidAlgorithmParameterException exc) {
//			logger.info("Encrypt InvalidAlgorithmParameterException  {}",exc.getMessage());
//		} catch (IllegalBlockSizeException exc) {
//			logger.info("Encrypt IllegalBlockSizeException  {}",exc.getMessage());
//		} catch (BadPaddingException exc) {
//			logger.info("Encrypt BadPaddingException  {}",exc.getMessage());
//		} catch (Exception exc) {
//			logger.info("Encrypt SuperException  {}",exc.getMessage());
//			
//		}
//		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
	}
	
	
	@PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public  ResponsePacket<Object> decrypt(@RequestBody IVEDRequest request) {
		logger.info("IVControlller :: Decrypt Reqeust Packet = {} ", request);
		
		try {
			 String decryptedPayload = iVEDServiceImpl.decrypt(request.getEncryptedPayload(), request.getSecretHexKey());
			 if(decryptedPayload.isEmpty()) {
				 logger.info("Decryption is empty: {}", decryptedPayload);
				 return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
			 }
		     return new ResponsePacket<Object>(decryptedPayload, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		}catch (Exception e) {
			logger.info("Decrypt Error ::  {}",e.getMessage());
		}
		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);

	}
		
//		IvParameterSpec ivSpec;
//		SecretKeySpec skeySpec;
//		Cipher cipher;
//		String decryptedText = "";
//		try {
//			decryptedText="";
//			//decoding the Hexadecimal IV to bytes
//			byte[] hexIvBytes = Hex.decodeHex(request.getHexIv().toCharArray());
//			
//			if(hexIvBytes.length==16) {
//			ivSpec = new IvParameterSpec(hexIvBytes);
//			}
//			else {	
//				logger.info("Exception Decrypt :: Invalid IV Length , Must be 16 Bytes");
//				throw new Exception("Invalid IV Length, Must be 16 Bytes");
//			}
//			//decoding the Hexadecimal key to bytes 
//			byte[] secretKeyHexbytes = Hex.decodeHex(request.getSecretHexKey().toCharArray());
//			//creating secret key spec
//			if(secretKeyHexbytes.length==32 || secretKeyHexbytes.length ==24 || secretKeyHexbytes.length ==16) {
//				skeySpec = new SecretKeySpec(secretKeyHexbytes,"AES");
//				}
//				else {
//					logger.info("Exception Decrypt :: Invalid Key Length, Must be 16/24/32 bytes");
//					throw new Exception("Invalid Key Length, Must be 16/24/32 bytes");
//				}
//				
//			byte[] encryptedPayloadBytes = Base64.getDecoder().decode(request.getEncryptedPayload());
//
//			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//			cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivSpec);
//			
//			byte[] decryptedBytes = cipher.doFinal(encryptedPayloadBytes);
//			decryptedText = new String(decryptedBytes);
//			// creating a string with the decrypted bytes
//			return new ResponsePacket<Object>(decryptedText, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
//
//		}  catch (NoSuchAlgorithmException exc) {
//			logger.info("Decrypt NoSuchAlgorithmException  {}",exc.getMessage());
//		} catch (NoSuchPaddingException exc) {
//			logger.info("Decrypt NoSuchPaddingException  {}",exc.getMessage());
//		} catch (InvalidKeyException exc) {
//			logger.info("Decrypt InvalidKeyException  {}",exc.getMessage());
//		} catch (InvalidAlgorithmParameterException exc) {
//			logger.info("Decrypt InvalidAlgorithmParameterException  {}",exc.getMessage());
//		} catch (IllegalBlockSizeException exc) {
//			logger.info("Decrypt IllegalBlockSizeException  {}",exc.getMessage());
//		} catch (BadPaddingException exc) {
//			logger.info("Decrypt BadPaddingException  {}",exc.getMessage());
//		} catch (Exception exc) {
//			logger.info("Decrypt SuperException  {}",exc.getMessage());
//		}
//		return new ResponsePacket<Object>(null, MonexoConstant.statusCode.get("204"), MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG);
	
}
