package com.monexo.service;

import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.UserDetails;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.AppsFlyRequest;
import com.monexo.request.AppsFlyerCSVData;
import com.monexo.request.AppsFlyerUserRequest;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;


@Service
public class AppsFlyerService {

	private static final Logger logger = LogManager.getLogger(AppsFlyerService.class);
	
	@Value("${flyy.partner-key}")
	private String partnerKey;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Value("${spring.profiles.active}")
	private String profile;
	
	@Value("${salesforce.apiurl.appsFlyerUrl}")
	private String appsFlyerBaseUrl;
	
	@Value("${salesforce.apiurl.nonOrganicAFInAppEvent}")
	private String nonOrganicAFInAppEvent;
	
	@Autowired
	private UserDetailRepository userDetailRepository;
	
	public void appsFlyTriggerEvent(AppsFlyerUserRequest request) {
		
			logger.info("AppsFlyer Request Packet :: {}", request);
			try {
				
				if(!profile.equalsIgnoreCase("prod")){
					throw new Exception("AppsFlyer Service will Work on PROD only");
				}
				String appsFlyerKey = "";
				String appsFlyerUrl = "";
				UserDetails user = userDetailRepository.findByCustomerId(request.getCustomerId());
				
				if(user== null) {
					logger.info("AppsFlyer Service User is not valid CID:: {}", request.getCustomerId());
					throw new Exception("AppsFlyer Service User is not valid CID:: " + request.getCustomerId());
				}
				if(user.getAppsflyerId()== null || user.getAppsflyerId().isEmpty()) {
					logger.info("AppsFlyer Service User not have a AppsFlyer_ID CID:: {}", request.getCustomerId());
					throw new Exception("AppsFlyer Service User not have a AppsFlyer_ID CID:: " + request.getCustomerId());
				}
				
				
		
				if(user.isPartner() || user.isEmployee()) {
					appsFlyerKey = MonexoConstant.APPSFLYER_PARTNER_KEY;
					if(request.getOs().equalsIgnoreCase(MonexoConstant.ANDROID)) {
						appsFlyerUrl = appsFlyerBaseUrl.replace("appid", MonexoConstant.PARTNER_ANDROID_APP_ID);
						logger.info("AppsFlyer Partner Android {}",appsFlyerUrl);
					}else if(request.getOs().equalsIgnoreCase(MonexoConstant.IOS)) {
						appsFlyerUrl = appsFlyerBaseUrl.replace("appid", MonexoConstant.PARTNER_IOS_APP_ID);
						logger.info("AppsFlyer Partner IOS {}",appsFlyerUrl);
					}
				}else{
					appsFlyerKey = MonexoConstant.APPSFLYER_INVESTER_KEY;
					if(request.getOs().equalsIgnoreCase(MonexoConstant.ANDROID)) {
						appsFlyerUrl = appsFlyerBaseUrl.replace("appid", MonexoConstant.INVESTER_ANDROID_APP_ID);
						logger.info("AppsFlyer Invester Android {}",appsFlyerUrl);
					}else if(request.getOs().equalsIgnoreCase(MonexoConstant.IOS)) {
						appsFlyerUrl = appsFlyerBaseUrl.replace("appid", MonexoConstant.INVESTER_IOS_APP_ID);
						logger.info("AppsFlyer Invester IOS {}",appsFlyerUrl);
					}
				}
				
				HttpHeaders headers = new HttpHeaders();
					headers.add("authentication", appsFlyerKey);
					headers.setContentType(MediaType.APPLICATION_JSON);
					String eventVal ="{ \"af_revenue\": \""+request.getRevenue()+"\", \"af_currency\": \""+MonexoConstant.INR+"\"}"; 
				
				AppsFlyRequest appsFlyRequest = new AppsFlyRequest();
					appsFlyRequest.setAppsflyer_id(user.getAppsflyerId());
					appsFlyRequest.setEventName(request.getEvent());
					appsFlyRequest.setCustomer_user_id(request.getCustomerId());
					appsFlyRequest.setEventValue(eventVal);
					
				logger.info("AppsFlyer Request === {}", appsFlyRequest);
				HttpEntity<AppsFlyRequest> entity = new HttpEntity<AppsFlyRequest>(appsFlyRequest, headers);
				System.out.println("entity " + entity);
				
				String appsflyerResponse = restTemplate.exchange(appsFlyerUrl, HttpMethod.POST, entity, String.class).getBody();
				logger.info("AppsFlyer Response=== {}", appsflyerResponse);
				
				if(!appsflyerResponse.equals("ok")) {
					throw new Exception("appsflyer is not working ");
				}
				
			}catch (Exception e) {
				logger.error("Error Message ::{} Error: {}", e.getMessage(), e);
			}
		}
	
		public void appsFlySaveCSV(String appId) throws Exception {
			
			if(!profile.equalsIgnoreCase("prod")){
				throw new Exception("AppsFlyer CSV Data Service will Work on PROD only");
			}
			
			logger.info("appsFlySaveCSV appId :: {}",appId);
			LocalDate localDate = new LocalDate();			
			String appsFlyerUrl = nonOrganicAFInAppEvent.replace(MonexoConstant.APPID, appId);
			
			String urlTemplate = UriComponentsBuilder.fromHttpUrl(appsFlyerUrl)
//					.queryParam("api_token", MonexoConstant.AF_API_TOKEN)
			        .queryParam("from", localDate.minusDays(1))
			        .queryParam("to", localDate.minusDays(1))			        
			        .queryParam("event_name", MonexoConstant.AF_REGISTER) 
			        .encode()
			        .toUriString();

			logger.info("appsFlySaveCSV URL :: {}",urlTemplate);
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(new MediaType("text", "csv")));
			headers.setBearerAuth(MonexoConstant.AF_BEARER_TOKEN);
			RequestCallback requestCallback = request -> {
            request.getHeaders().addAll(headers);
        };
			List<AppsFlyerCSVData> AppsFlyerCSV = 
					restTemplate.execute(new URI(urlTemplate), HttpMethod.GET, requestCallback, 
							clientHttpResponse -> {
								InputStreamReader reader = new InputStreamReader(clientHttpResponse.getBody());
								CsvToBean<AppsFlyerCSVData> csvToBean = new CsvToBeanBuilder<AppsFlyerCSVData>(reader)
										.withType(AppsFlyerCSVData.class)
										.withSeparator(',')
										.withIgnoreLeadingWhiteSpace(true)
										.build();
								return csvToBean.stream().collect(Collectors.toList());
	        });
			
			logger.info("appsFlySaveCSV List :: {}",AppsFlyerCSV);
			
			if(AppsFlyerCSV !=null && !AppsFlyerCSV.isEmpty())
				for(AppsFlyerCSVData data : AppsFlyerCSV ) {
					String 	user = userDetailRepository.getcustomerid(data.getCustomerId());
						if(user!= null) {
							logger.info("appsFlySaveCSV customerId_inserted :: {}", data.getCustomerId());
							userDetailRepository.updateCSV(data.getCustomerId(), data.getMediaSource(), data.getCampaign(), data.getAdvId());
						}				
				}
			logger.info("appsFlySaveCSV Update Complete");
		}	
}
