package com.monexo.request;

public class PennydropMessageHeader {

	private String msgId;
	private String cnvId;
	private String extRefId;
	private String bizObjId;
	private String appId;
	private String timestamp;

	public String getMsgId() {
		return msgId;
	}

	public void setMsgId(String msgId) {
		this.msgId = msgId;
	}

	public String getCnvId() {
		return cnvId;
	}

	public void setCnvId(String cnvId) {
		this.cnvId = cnvId;
	}

	public String getExtRefId() {
		return extRefId;
	}

	public void setExtRefId(String extRefId) {
		this.extRefId = extRefId;
	}

	public String getBizObjId() {
		return bizObjId;
	}

	public void setBizObjId(String bizObjId) {
		this.bizObjId = bizObjId;
	}

	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	@Override
	public String toString() {
		return "PennydropMessageHeader [msgId=" + msgId + ", cnvId=" + cnvId + ", extRefId=" + extRefId + ", bizObjId="
				+ bizObjId + ", appId=" + appId + ", timestamp=" + timestamp + "]";
	}

}
