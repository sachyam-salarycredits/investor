package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@Entity
@Table(name="fly_event_sf" )
@ToString
public class FlyEventSfEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@Column (name ="cid")
	private String cid;
	
	@Column (name ="event_name")
	private String eventName;
	
	@Column (name ="created_date")
	private String createdDate;
	
	@Column (name ="data")
	private String data;
	
	@Column (name ="flag" , columnDefinition = "tinyint(1) default false")
	private boolean flag;
}
