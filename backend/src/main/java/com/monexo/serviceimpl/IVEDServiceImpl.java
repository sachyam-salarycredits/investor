package com.monexo.serviceimpl;


import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;


@Service
public class IVEDServiceImpl {
	
	private static final Logger logger = LogManager.getLogger(IVEDServiceImpl.class);
	
	private static SecureRandom random;
    private static final int lowAsciiLimit = 47;
    private static final int highAsciiLimit = 126;
    private static String initVector;
    private static IvParameterSpec ivSpec;
    private static SecretKeySpec skeySpec;
    private static Cipher cipher;
    private static String finalEncryptedPayload;
    private static String decryptedText;
    
    static {
        random = new SecureRandom();
        finalEncryptedPayload = "";
        decryptedText = "";
    }
    
    public static String generateIv() {
        final int ivLength = 16;
        final StringBuilder finalIvBuffer = new StringBuilder(ivLength);
        for (int i = 0; i < ivLength; ++i) {
            final int randomNumber = 47 + (int)(random.nextFloat() * 80.0f);
            finalIvBuffer.append((char)randomNumber);
        }
        return finalIvBuffer.toString();
    }
    public static String encrypt(final String dataToEncrypt, final String secretHexKey) throws Exception {
        try {
            finalEncryptedPayload = "";
            final byte[] secretKeyHexbytes = Hex.decodeHex(secretHexKey.toCharArray());
            initVector = generateIv();
            ivSpec = new IvParameterSpec(initVector.getBytes("UTF-8"));
            if (secretKeyHexbytes.length == 32 || secretKeyHexbytes.length == 24 || secretKeyHexbytes.length == 16) {
                skeySpec = new SecretKeySpec(secretKeyHexbytes, "AES");
                (cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING")).init(1, skeySpec, ivSpec);
                final byte[] encryptedBytes = cipher.doFinal(dataToEncrypt.toString().getBytes());
                final byte[] finalarray = new byte[initVector.length() + encryptedBytes.length];
                System.arraycopy(initVector.getBytes(), 0, finalarray, 0, initVector.getBytes().length);
                System.arraycopy(encryptedBytes, 0, finalarray, initVector.getBytes().length, encryptedBytes.length);
                return finalEncryptedPayload = Base64.getEncoder().encodeToString(finalarray);
            }
            return decryptedText = new String("");
        }
        catch (Exception e) {
        	logger.info("decrypt Error :: {}",e.getMessage());
            return finalEncryptedPayload;
        }
    }
    
    public String decrypt(final String encrypted, final String secretKey) throws Exception {
        try {
            decryptedText = "";
            final byte[] secretKeyHexbytes = Hex.decodeHex(secretKey.toCharArray());
            if (secretKeyHexbytes.length == 32 || secretKeyHexbytes.length == 24 || secretKeyHexbytes.length == 16) {
                skeySpec = new SecretKeySpec(secretKeyHexbytes, "AES");
                final byte[] encryptedCombinedBytes = Base64.getDecoder().decode(encrypted);
                final byte[] iv = Arrays.copyOfRange(encryptedCombinedBytes, 0, 16);
                final byte[] encryptedPayload = Arrays.copyOfRange(encryptedCombinedBytes, iv.length, encryptedCombinedBytes.length);
                ivSpec = new IvParameterSpec(iv);
                (cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")).init(2, skeySpec, ivSpec);
                final byte[] decryptedBytes = cipher.doFinal(encryptedPayload);
                return decryptedText = new String(decryptedBytes);
            }
            return decryptedText = new String("");
        }
        
        catch (Exception e) {
        	logger.info("decrypt Error :: {}",e.getMessage());
            return decryptedText;
        }
    }

}
