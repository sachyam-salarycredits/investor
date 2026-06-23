package com.monexo.entity;

import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.validation.constraints.NotEmpty;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;
import com.monexo.jwt.JwtResponse;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "USER_DETAILS")
@Setter
@Getter
public class UserDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="id")
	private int id;

	@Column(name = "customer_id",unique = true,nullable = false)
	private String customerId;
	
	@NotEmpty
	@Column(name = "FULL_NAME")
	private String fullName;

	@NotEmpty
	@Column(name = "phone_number",nullable = false)
	private String phoneNumber;

	@Column(name = "email")
	private String email;

	@Column(name = "aadhar_number")
	private String aadharNumber;
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "pan_id", referencedColumnName = "PAN_ID")
	private PanDetails panDetails;
	
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "jwt_user_id", referencedColumnName = "id")
    private DAOUser jwtUser;
	
	@OneToOne
	@JoinColumn(name = "state_id", referencedColumnName = "id",nullable = false)
	private ScreenState screenState;
	

	@Column(name = "profile_url")
	private String profileUrl;

	

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
	
	@Transient
	private JwtResponse jwtResponse;
	
	@Column(name = "user_type")
	private String userType;
	
	@Column(name = "refer_by")
	private String referBy;
	
	@Column(name = "is_partner")
	@JsonIgnore
	private boolean partner;
	
	@Column(name = "is_employee")
	@JsonIgnore
	private boolean employee;
	
	@Column(name = "is_investor")
	@JsonIgnore
	private boolean investor;
	
	@Column(name = "is_first_time_login")
	@JsonIgnore
	private boolean firstTimeLogin;
	
	@Column(name = "os_type")
	private String osType;
	
	@Column(name = "media_source")
	private String mediaSource;
	
	@Column(name = "campaign")
	private String campaign;
	
	@Column(name = "appsflyer_id")
	private String appsflyerId;
	
	@Column(name = "advertisement_id")
	private String advId;
	
	private String agent_code;
	
	private String refer_code;

	@Override
	public String toString() {
		return "UserDetails JSON : "+new Gson().toJson(this);
	}

}
