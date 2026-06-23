package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "app_version")
@Setter
@Getter
public class AppVersion {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column (name ="`id`" ,nullable = false)
	private Integer id;
	
	@Column (name ="os")
	private String os;
	
	@Column (name ="app_version")
	private String appVersion;

	@Column (name ="call_support")
	private String callSupport;
	
	@Column (name ="app_type")
	private String appType;
	
	@Column (name = "force_update")
	private boolean forceUpdate;
	
	@Override
	public String toString() {
		return "AppVersion [id=" + id + ", os=" + os + ", appVersion=" + appVersion + ", callSupport=" + callSupport
				+ ", appType=" + appType +", forceUpdate=" + forceUpdate + "]";
	}

}
