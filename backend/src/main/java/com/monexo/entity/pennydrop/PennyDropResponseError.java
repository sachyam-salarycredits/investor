package com.monexo.entity.pennydrop;

public class PennyDropResponseError {
	private String cd;
	private String rsn;

	public String getCd() {
		return this.cd;
	}

	public void setCd(String cd) {
		this.cd = cd;
	}

	public String getRsn() {
		return this.rsn;
	}

	public void setRsn(String rsn) {
		this.rsn = rsn;
	}

	@Override
	public String toString() {
		return "PennyDropResponseError [cd=" + cd + ", rsn=" + rsn + "]";
	}


}
