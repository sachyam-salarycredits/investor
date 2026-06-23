package com.monexo.service;

import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import com.monexo.serviceimpl.JWTAccessTokenResp;

public interface JwtTokenService {
	
	JWTAccessTokenResp getAccessToken();
	MappingJackson2HttpMessageConverter getMappingJackson2HttpMessageConverter();

}
