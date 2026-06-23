package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import com.google.gson.Gson;

@Entity
@Table( name ="file_uploads")
public class FileUploads {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="id")
	private int id;

	@Column(name = "customer_id",unique = true,nullable = false)
	private String customerId;
	
	
	@Column (name ="upload_url")
	private String uploadUrl;
	
	
	@Lob
	@Column(name ="upload_file")
	private String uploadFile;


	public String getCustomerId() {
		return customerId;
	}


	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}


	public String getUploadUrl() {
		return uploadUrl;
	}


	public void setUploadUrl(String uploadUrl) {
		this.uploadUrl = uploadUrl;
	}


	public String getUploadFile() {
		return uploadFile;
	}


	public void setUploadFile(String uploadFile) {
		this.uploadFile = uploadFile;
	}


	public int getId() {
		return id;
	}


	public void setId(int id) {
		this.id = id;
	}


	@Override
	public String toString() {
		return "FileUploads JSON : "+new Gson().toJson(this);
	}
	
	
}
