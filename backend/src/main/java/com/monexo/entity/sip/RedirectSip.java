package com.monexo.entity.sip;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "`redirect_sip`")
public class RedirectSip {
	@Id
	@Column(name = "`id`")
	private String customerRecordId;

	@Column(name = "`url`")
	private String url;
	
	private String auth_mode;
	private String return_url;
	private String auth_attempts;
	private String response_code;
	private String short_url;
	
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "response_sip_id", referencedColumnName = "id")
	private ResponseSip response;

    

	public String getCustomerRecordId() {
		return customerRecordId;
	}

	public void setCustomerRecordId(String customerRecordId) {
		this.customerRecordId = customerRecordId;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getAuth_mode() {
		return auth_mode;
	}

	public void setAuth_mode(String auth_mode) {
		this.auth_mode = auth_mode;
	}

	public String getReturn_url() {
		return return_url;
	}

	public void setReturn_url(String return_url) {
		this.return_url = return_url;
	}

	public String getAuth_attempts() {
		return auth_attempts;
	}

	public void setAuth_attempts(String auth_attempts) {
		this.auth_attempts = auth_attempts;
	}

	public String getResponse_code() {
		return response_code;
	}

	public void setResponse_code(String response_code) {
		this.response_code = response_code;
	}

	public String getShort_url() {
		return short_url;
	}

	public void setShort_url(String short_url) {
		this.short_url = short_url;
	}

	public ResponseSip getResponse() {
		return response;
	}

	public void setResponse(ResponseSip response) {
		this.response = response;
	}

	@Override
	public String toString() {
		return "RedirectSip [customerRecordId=" + customerRecordId + ", url=" + url + ", auth_mode=" + auth_mode
				+ ", return_url=" + return_url + ", auth_attempts=" + auth_attempts + ", response_code=" + response_code
				+ ", short_url=" + short_url + ", response=" + response + "]";
	}

	
    
}
