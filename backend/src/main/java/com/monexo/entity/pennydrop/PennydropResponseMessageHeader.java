package com.monexo.entity.pennydrop;

public class PennydropResponseMessageHeader {
	private String rslt;
	private PennyDropResponseError error;

	public String getRslt() {
		return this.rslt;
	}

	public void setRslt(String rslt) {
		this.rslt = rslt;
	}

	public PennyDropResponseError getError() {
		return this.error;
	}

	public void setError(PennyDropResponseError error) {
		this.error = error;
	}

	@Override
	public String toString() {
		return "PennydropResponseMessageHeader [rslt=" + rslt + ", error=" + error + "]";
	}
	
	

}
