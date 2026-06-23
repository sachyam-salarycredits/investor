package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "screen_state")
public class ScreenState {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name ="id")
	private int id;
	
	
	@Column (name = "`state`",unique = true,nullable = false)
	private Integer state;
	
	@Column (name = "state_name",unique = true, nullable = false)
	private String staeeName;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public String getStaeeName() {
		return staeeName;
	}

	public void setStaeeName(String
			staeeName) {
		this.staeeName = staeeName;
	}


	

	
	

}
