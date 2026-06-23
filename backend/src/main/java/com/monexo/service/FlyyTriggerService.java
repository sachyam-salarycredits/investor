package com.monexo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.monexo.config.MonexoConstant;
import com.monexo.dto.FlyySegmentDTO;
import com.monexo.dto.Offer;
import com.monexo.entity.FlyVideoEntity;
import com.monexo.entity.UserDetails;
import com.monexo.marketplace.response.UserTokenResponse;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.FlyyRequest;
import com.monexo.request.FlyyUserTokenRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.serviceimpl.CommonService;

@Service
public class FlyyTriggerService {

	@Value("${flyy.partner-key}")
	private String partnerKey;

	@Autowired
	private RestTemplate restTemplate;

	@Value("${salesforce.apiurl.flyyUrl}")
	private String flyyUrl;

	@Value("${salesforce.apiurl.flyyUserTokenUrl}")
	private String flyyUserTokenUrl;

	@Value("${salesforce.apiurl.flyyOfferUrl}")
	private String flyyOfferUrl;

	@Value("${salesforce.apiurl.flyySegmentUrl}")
	private String flyySegmentUrl;

	@Value("${salesforce.apiurl.flyyGetSegmentbyUser}")
	private String flyyGetSegmentbyUser;

	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private CommonService commonService;

	private static final Logger logger = LogManager.getLogger(FlyyTriggerService.class);

	public void flyyTrigger(FlyyRequest flyyRequest) {

		logger.info("Flyy trigger Request Packet :: " + flyyRequest);

		try {

			HttpHeaders headers = new HttpHeaders();
			headers.add("PARTNER-KEY", partnerKey);
			headers.setContentType(MediaType.APPLICATION_JSON);

			String apiName = flyyUrl;
			logger.info("flyy API=== " + apiName);

			HttpEntity<FlyyRequest> entity = new HttpEntity<FlyyRequest>(flyyRequest, headers);

			String str = restTemplate.exchange(apiName, HttpMethod.POST, entity, String.class).getBody();

			logger.info("FlyyTriggerResponse=== " + str);

		}

		catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			e.printStackTrace();
		}

	}

	public ResponsePacket<Object> flyyUserToken(FlyyUserTokenRequest flyyUserTokenRequest) {

		logger.info("FlyyUserToken started Request Packet :: {}", flyyUserTokenRequest);

		String msg = "";
		String code = "";
		Object data = null;
		try {

			// set Header
			HttpHeaders headers = new HttpHeaders();
			headers.add("PARTNER-KEY", partnerKey);
			headers.setContentType(MediaType.APPLICATION_JSON);

			// create request URL for flyyUserToken
			String apiName = flyyUserTokenUrl.replace(MonexoConstant.EXT_USER_ID, flyyUserTokenRequest.getExtUserId());
			;
			logger.info("flyy API=== {}", apiName);

			HttpEntity<FlyyUserTokenRequest> entity = new HttpEntity<>(flyyUserTokenRequest, headers);

			String flyUserTokenRespones = restTemplate.exchange(apiName, HttpMethod.POST, entity, String.class)
					.getBody();

			UserTokenResponse response = new Gson().fromJson(flyUserTokenRespones, UserTokenResponse.class);

			logger.info("flyyUserTokenResponse=== {}", response);
			data = response;
			code = response.getResponse_code();

		}

		catch (Exception e) {
			logger.error("FlyyUserToken Error ::  while fetching userToken ::{}", e.getMessage());
			code = "400";
			msg = MonexoConstant.SOME_INTERNAL_ERROR_CHECK_LOG;
		}
		return new ResponsePacket<>(data, code, msg);
	}

	public ResponsePacket<Object> getOfferByCId(String cid) {
		logger.info("Flyy getOfferByCId Request cid ::{} ", cid);

		try {
			HttpHeaders headers = new HttpHeaders();
			headers.add("PARTNER-KEY", partnerKey);
			headers.setContentType(MediaType.APPLICATION_JSON);

			String apiName = flyyOfferUrl.replace(MonexoConstant.EXT_USER_ID, cid);
			logger.info("flyy API=== " + apiName);

			HttpEntity<FlyyRequest> entity = new HttpEntity<FlyyRequest>(headers);

			// Object obj = restTemplate.exchange(apiName, HttpMethod.GET, entity,
			// Object.class).getBody();
			String obj = restTemplate.exchange(apiName, HttpMethod.GET, entity, String.class).getBody();
			logger.info("Flyy getOfferByCId Request cid {}", obj);

			Offer offer = null;
			String url = null;
			FlyVideoEntity flyVideoEntity = null;
			if (obj != null) {
				ObjectMapper om = new ObjectMapper();
				try {
					offer = om.readValue(obj.toString(), Offer.class);
				} catch (JsonProcessingException e) {
					logger.error("JsonProcessingException :: {}", e.getMessage());
				}

				if (offer.getItems() != null) {
					logger.info(" reffers entretd:: {}", offer.getItems());
					for (int i = 0; i < offer.getItems().size(); i++) {
						flyVideoEntity = commonService.getflyUrl(String.valueOf(offer.getItems().get(i).getId()));
						if (flyVideoEntity != null) {
							
							if( flyVideoEntity.isIconURLReq() == true && flyVideoEntity.getIconURL()!= null)    
									offer.getItems().get(i).setIcon_url(flyVideoEntity.getIconURL());
							
							if(flyVideoEntity.isGifURLReq() == true && flyVideoEntity.getGifurl()!= null)    
								offer.getItems().get(i).setGif_url(flyVideoEntity.getGifurl());
								
							if(flyVideoEntity.isTitleReq() == true && flyVideoEntity.getTitle()!= null)    
								offer.getItems().get(i).setTitle(flyVideoEntity.getTitle());	
							
							if(flyVideoEntity.isScreenCodeReq() == true && flyVideoEntity.getScreenCode()!= null)    
								offer.getItems().get(i).setScreen_code(flyVideoEntity.getScreenCode());
							
							if(flyVideoEntity.isVideoURLReq() == true && flyVideoEntity.getVideoUrl()!= null)    
								offer.getItems().get(i).setFly_vedio_url(flyVideoEntity.getVideoUrl());
								
						}
					}
				}
				return new ResponsePacket<Object>(offer, String.valueOf(offer.response_code), MonexoConstant.SUCCESS);
			}
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					"This Customer does not have any Offer");
		} catch (Exception e) {
			logger.error("Error " + e.getMessage(), e);
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"), "Something Went Wrong");
		}

	}

	public ResponsePacket<Object> updateSegment(String cid) {
		logger.info("Flyy updateSegment Request cid ::{} ", cid);

		try {
			HttpHeaders headers = new HttpHeaders();
			headers.add("PARTNER-KEY", partnerKey);
			headers.setContentType(MediaType.APPLICATION_JSON);

			String apiName = flyySegmentUrl.replace(MonexoConstant.EXT_USER_ID, cid);
			logger.info("flyy Segment API=== {}", apiName);

			FlyySegmentDTO flyyRequest = new FlyySegmentDTO();

			UserDetails user = this.userDetailRepository.findByCustomerId(cid);

			if (user.isPartner() || user.isEmployee()) {
				flyyRequest.setSegment_key("partner_users");
				flyyRequest.setSegment_title("Partner_Users");
			} else {
				flyyRequest.setSegment_key("invester_users");
				flyyRequest.setSegment_title("Invester_Users");
			}

			HttpEntity<FlyySegmentDTO> entity = new HttpEntity<FlyySegmentDTO>(flyyRequest, headers);

			Object obj = restTemplate.exchange(apiName, HttpMethod.POST, entity, Object.class).getBody();

			logger.info("UpdateSegment response from flyy {}", obj);

			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("Error :: {} while set Flyy Segment :: {}", e.getMessage(), e);
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					"This user is not valid please check");
		}
	}

	public ResponsePacket<Object> getSegmentbyCID(String cid) {
		logger.info("Flyy getOfferByCId Request cid ::{} ", cid);

		try {
			HttpHeaders headers = new HttpHeaders();
			headers.add("PARTNER-KEY", partnerKey);
			headers.setContentType(MediaType.APPLICATION_JSON);

			String apiName = flyyGetSegmentbyUser.replace(MonexoConstant.EXT_USER_ID, cid);
			logger.info("flyy get Segment by User === " + apiName);

			HttpEntity<FlyyRequest> entity = new HttpEntity<FlyyRequest>(headers);

			Object obj = restTemplate.exchange(apiName, HttpMethod.GET, entity, Object.class).getBody();

			logger.info("Flyy getSegment by User response {}", obj);

			return new ResponsePacket<>(obj, MonexoConstant.statusCode.get("200"), MonexoConstant.SUCCESS);
		} catch (Exception e) {
			logger.error("Error :: {} while get Flyy Segment by User :: {}", e.getMessage(), e);
			return new ResponsePacket<>(null, MonexoConstant.statusCode.get("204"),
					"This Customer does not have any Offer");
		}
	}

}
