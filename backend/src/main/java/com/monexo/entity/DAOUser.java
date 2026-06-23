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

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;

@Entity
@Table(name = "`jwt_user`")
public class DAOUser {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(name="`user_name`",nullable = false,unique = true)
	private String username;
	
	@Column(name="`record_id`") /* this record id will be decrept password */
	private String recordId;
	
	
	@Column(name="`token_clear`") /* this record id will be decrept password */
	private Boolean tokenClear;
	
	@Column(name="`password`") 
	@JsonIgnore
	private String password; /* this password will be enc password of record id */

	@Column(name="`sf_user`") 
	@JsonIgnore
	private Boolean sfUser; /* A sales force user can execute some private apis using this flag and respect username */

	
	@CreationTimestamp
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

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getRecordId() {
		return recordId;
	}

	public void setRecordId(String recordId) {
		this.recordId = recordId;
	}

	
	

	public Boolean getTokenClear() {
		return tokenClear;
	}

	public void setTokenClear(Boolean tokenClear) {
		this.tokenClear = tokenClear;
	}

	
	public Boolean getSfUser() {
		return sfUser;
	}

	public void setSfUser(Boolean sfUser) {
		this.sfUser = sfUser;
	}

	@Override
	public String toString() {
		return "DAOUser JSON : "+new Gson().toJson(this);
	}
		

}