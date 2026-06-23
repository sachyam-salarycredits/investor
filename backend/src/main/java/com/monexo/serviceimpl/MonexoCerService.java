package com.monexo.serviceimpl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Collections;

import javax.security.auth.x500.X500Principal;

import org.apache.http.client.HttpClient;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.monexo.entity.pennydrop.PennyDropAPIResponse;
import com.monexo.request.PennyDropAPIRequest;

@Service
public class MonexoCerService {
	private static final Logger logger = LogManager.getLogger(MonexoCerService.class);
	@Value("${penny-drop.api-key}")
	private String apiKey;

	@Value("${penny-drop.url}")
	private String url;
	@Value("${penny-drop.cer-path}")
	private String cerPath;
	@Value("${penny-drop.pfx-path}")
	private String pfxPath;
	@Value("${penny-drop.pfx-password}")
	private String pfxPassword;

	public PennyDropAPIResponse validateAccount(String sign, String timestamp, PennyDropAPIRequest request)
			throws Exception {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.add(com.utility.Constants.dev_timeStamp, timestamp);
		headers.add(com.utility.Constants.dev_sign, sign);
		char pass[] = pfxPassword.toCharArray();
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
		KeyStore keyStore = null;
		try {

			keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
			keyStore.load(new FileInputStream(new File(pfxPath)), pass);
			FileInputStream fis = new FileInputStream(cerPath);
			CertificateFactory cf = CertificateFactory.getInstance("X509");
			X509Certificate certificate = (X509Certificate) cf.generateCertificate(fis);
			byte[] encodedCertificate = certificate.getEncoded();
			PublicKey certificatePublicKey = certificate.getPublicKey();
			String certificateType = certificate.getType();
//			 certificate.verify(certificatePublicKey);
			X500Principal principal = certificate.getSubjectX500Principal();
			keyStore.setCertificateEntry(principal.getName("RFC2253"), certificate);
			SSLConnectionSocketFactory socketFactory = new SSLConnectionSocketFactory(new SSLContextBuilder()
					.loadTrustMaterial(null, new TrustSelfSignedStrategy()).loadKeyMaterial(keyStore, pass).build());
			HttpClient httpClient = HttpClients.custom().setSSLSocketFactory(socketFactory).build();
			ClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
			((HttpComponentsClientHttpRequestFactory) requestFactory).setConnectTimeout(20000);
			((HttpComponentsClientHttpRequestFactory) requestFactory).setConnectionRequestTimeout(20000);
			((HttpComponentsClientHttpRequestFactory) requestFactory).setReadTimeout(30000);

//			 System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2");
			logger.info("Ready for Penyy Drop Call update--------------------------------------------------Sign :: "+sign+"    timeStamp :"+timestamp);
			RestTemplate restTemplate = new RestTemplate(requestFactory);
			HttpEntity<PennyDropAPIRequest> entity = new HttpEntity<PennyDropAPIRequest>(request, headers);
			try {
				ResponseEntity<PennyDropAPIResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity,
						PennyDropAPIResponse.class);
				return response.getBody();
			} catch (RestClientException e) {
				logger.error("Error RestClientException " + e.getMessage(), e);

				throw new Exception(e);
			}

//			return verifyAccByPennyDorp(request,headers);
		} catch (KeyManagementException | UnrecoverableKeyException | NoSuchAlgorithmException | KeyStoreException
				| IOException | CertificateException e) {
			logger.error("Error " + e.getMessage(), e);

			throw new Exception(e);

		}

	}

}
