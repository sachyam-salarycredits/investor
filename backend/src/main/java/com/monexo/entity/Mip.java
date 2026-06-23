package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.UpdateTimestamp;

import com.google.gson.Gson;

@Entity
@Table(name = "`mip`")
public class Mip {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private int id;

	@NotBlank
	@NotNull
	@Column(name = "`customer_id`", nullable = false, unique = true)
	private String customerId;

	@Column(name = "`mip_partner_id`")
	private String mipPartnerId;

	

	@Column(name = "`mip_option_id`")
	private Integer mipOptionId;

	@Column(name = "`mip_is`")
	private Boolean mipIs;
	
	@Column(name = "`enable`")
	private Boolean enable = true;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
	
	
	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}


	public Boolean getMipIs() {
		return mipIs;
	}

	public void setMipIs(Boolean mipIs) {
		this.mipIs = mipIs;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	

	public String getMipPartnerId() {
		return mipPartnerId;
	}

	public void setMipPartnerId(String mipPartnerId) {
		this.mipPartnerId = mipPartnerId;
	}

	

	public Integer getMipOptionId() {
		return mipOptionId;
	}

	public void setMipOptionId(Integer mipOptionId) {
		this.mipOptionId = mipOptionId;
	}

	

	public Boolean getEnable() {
		return enable;
	}

	public void setEnable(Boolean enable) {
		this.enable = enable;
	}

	@Override
	public String toString() {
		return "Mip JSON : "+new Gson().toJson(this);
	}
	

}
