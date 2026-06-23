package com.monexo.exception;

public class NoDataFoundException extends RuntimeException{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8417490884454285191L;

	private int errorCode;
	private String errorMessage;

	public NoDataFoundException(Throwable throwable) {
		super(throwable);
	}

	public NoDataFoundException(String msg, Throwable throwable) {
		super(msg, throwable);
	}

	public NoDataFoundException(String msg) {
		super(msg);
	}

	public NoDataFoundException(String message, int errorCode) {
		super();
		this.errorCode = errorCode;
		this.errorMessage = message;
	}


	public void setErrorCode(int errorCode) {
		this.errorCode = errorCode;
	}

	public int getErrorCode() {
		return errorCode;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	@Override
	public String toString() {
		return this.errorCode + " : " + this.getErrorMessage();
	}
}
