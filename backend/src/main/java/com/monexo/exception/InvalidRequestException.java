package com.monexo.exception;

public class InvalidRequestException extends RuntimeException{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8417490884454285191L;
	
	public InvalidRequestException(String message) {
		super(message);
	}
}
