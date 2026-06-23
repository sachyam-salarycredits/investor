package com.monexo.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


@Entity
@Table(name ="`mip_partner`")
public class MipPartner implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7396355260972734364L;

	@Id
	@Column(name = "`id`")
	private String mipPartnerId;
	
	@Column(name = "`partner_name`")
	private String partnerName;
	
	@Column(name = "`cause_name`")
	private String causeName;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
	
	@Column(name = "`IS_80G_Certificate_Enabled`")
	private Boolean is80GCertificateEnabled;
	
	@Column(name = "`card_art_url`")
	private String cardArtUrl;
	
	public MipPartner() {
	}

	public MipPartner(String mipPartnerId, String partnerName, String causeName, Boolean is80gCertificateEnabled) {
		super();
		this.mipPartnerId = mipPartnerId;
		this.partnerName = partnerName;
		this.causeName = causeName;
		is80GCertificateEnabled = is80gCertificateEnabled;
	}
	public String getMipPartnerId() {
		return mipPartnerId;
	}
	public void setMipPartnerId(String mipPartnerId) {
		this.mipPartnerId = mipPartnerId;
	}
	public String getPartnerName() {
		return partnerName;
	}
	public void setPartnerName(String partnerName) {
		this.partnerName = partnerName;
	}
	public String getCauseName() {
		return causeName;
	}
	public void setCauseName(String causeName) {
		this.causeName = causeName;
	}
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
	

	public String getCardArtUrl() {
		return cardArtUrl;
	}

	public void setCardArtUrl(String cardArtUrl) {
		this.cardArtUrl = cardArtUrl;
	}

	public Boolean getIs80GCertificateEnabled() {
		return is80GCertificateEnabled;
	}




	public void setIs80GCertificateEnabled(Boolean is80gCertificateEnabled) {
		is80GCertificateEnabled = is80gCertificateEnabled;
	}
	
	@Override
	public String toString() {
		return "MipPartner [mipPartnerId=" + mipPartnerId + ", partnerName=" + partnerName + ", causeName=" + causeName
				+ ", cardArtUrl=" + cardArtUrl + ", IS_80G_Certificate_Enabled=" + is80GCertificateEnabled + "]";
	}
	
	
	


}
