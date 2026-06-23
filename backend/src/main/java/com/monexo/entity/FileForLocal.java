package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name = "local_file")
public class FileForLocal {
	
	@Id
	@Column (name ="upload_urltoall")
	private String uploadUrltoAll;

	public String getUploadUrltoAll() {
		return uploadUrltoAll;
	}

	public void setUploadUrltoAll(String uploadUrltoAll) {
		this.uploadUrltoAll = uploadUrltoAll;
	}
	

}
