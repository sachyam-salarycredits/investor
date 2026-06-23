package com.monexo.request;

public class PennydropPaymentTransactionRequest {

	private PennydropMessageHeader msgHdr;
	private PennydropMessageBody msgBdy;

	public PennydropMessageHeader getMsgHdr() {
		return this.msgHdr;
	}

	public void setMsgHdr(PennydropMessageHeader msgHdr) {
		this.msgHdr = msgHdr;
	}

	public PennydropMessageBody getMsgBdy() {
		return this.msgBdy;
	}

	public void setMsgBdy(PennydropMessageBody msgBdy) {
		this.msgBdy = msgBdy;
	}

	@Override
	public String toString() {
		return "PennydropPaymentTransactionRequest [msgHdr=" + msgHdr + ", msgBdy=" + msgBdy + "]";
	}

}
