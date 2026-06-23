package com.monexo.entity;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.sun.istack.NotNull;

@Entity
@Table(name ="`mip_option`")
public class MipOption {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private int id;
	
	@NotNull
	@Column(name = "`option_name`")
	private String optionName;
	
	@Column(name = "`certificate_80G_available`")
	private Boolean  certificate80gAvailable;
	
	@Column(name = "`art_url`")
	private String artUrl;
	
	@Column(name = "`intrest_percent`")
	private String intrestPercent;

	@Transient
	private List<MipPartner> partnerList;
	
	

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getOptionName() {
		return optionName;
	}

	public void setOptionName(String optionName) {
		this.optionName = optionName;
	}

	public Boolean getCertificate80gAvailable() {
		return certificate80gAvailable;
	}

	public void setCertificate80gAvailable(Boolean certificate80gAvailable) {
		this.certificate80gAvailable = certificate80gAvailable;
	}

	public String getArtUrl() {
		return artUrl;
	}

	public void setArtUrl(String artUrl) {
		this.artUrl = artUrl;
	}

	public List<MipPartner> getPartnerList() {
		return partnerList;
	}

	public void setPartnerList(List<MipPartner> partnerList) {
		this.partnerList = partnerList;
	}

	
	

	public String getIntrestPercent() {
		return intrestPercent;
	}

	public void setIntrestPercent(String intrestPercent) {
		this.intrestPercent = intrestPercent;
	}

	@Override
	public String toString() {
		return "MipOption [id=" + id + ", optionName=" + optionName + ", certificate80gAvailable="
				+ certificate80gAvailable + ", artUrl=" + artUrl + ", intrestPercent=" + intrestPercent
				+ ", partnerList=" + partnerList + "]";
	}

	
	
}
