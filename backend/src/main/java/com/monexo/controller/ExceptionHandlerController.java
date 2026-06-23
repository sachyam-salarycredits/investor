package com.monexo.controller;

import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.monexo.config.MonexoConstant;
import com.monexo.exception.InvalidRequestException;
import com.monexo.exception.NoDataFoundException;
import com.monexo.response.ResponsePacket;

import feign.FeignException;

@RestControllerAdvice
public class ExceptionHandlerController {

	@ExceptionHandler(value = MethodArgumentNotValidException.class)
	public ResponsePacket<Object> exception(MethodArgumentNotValidException exception) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		data.setMessage(exception.getMessage());
		data.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
		return data;
	}

	@ExceptionHandler(value = InvalidRequestException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ResponsePacket<Object> invalidRequest(InvalidRequestException exception) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		data.setMessage(exception.getMessage());
		data.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("400")));
		return data;
	}
	
	@ExceptionHandler(value = Exception.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ResponsePacket<Object> invalidRequest(Exception exception) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		data.setMessage(MonexoConstant.INTERNAL_SERVER_ERROR);
		data.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("500")));
		return data;
	}

	@ExceptionHandler(value = NoDataFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ResponsePacket<Object> noDataFound(NoDataFoundException exception) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		data.setMessage(exception.getMessage());
		data.setStatusCode(String.valueOf(MonexoConstant.statusCode.get("404")));
		return data;
	}

	@ExceptionHandler(FeignException.class)
	public ResponsePacket<Object> handleFeignStatusException(FeignException e, HttpServletResponse response) {
		ResponsePacket<Object> data = new ResponsePacket<Object>();
		switch (e.status()) {

		case 400:
			data.setStatusCode(String.valueOf(e.status()));
			data.setMessage(MonexoConstant.BAD_REQUEST);
		case 402:
			data.setStatusCode(String.valueOf(e.status()));
			data.setMessage(MonexoConstant.INSUFFICIENT_CREDITS);

		}

		return data;
	}

}
