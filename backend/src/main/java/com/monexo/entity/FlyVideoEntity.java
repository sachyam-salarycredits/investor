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
@Table(name="fly_vedio")
@ToString
public class FlyVideoEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@Column(name = "video_type")
	private String videoType;

	@Column(name = "video_url")
	private String videoUrl;
	
	@Column(name = "fly_id")
	private String flyId;
	
	@Column(name = "title")
	private String title;

	@Column(name = "screen_code")
	private String screenCode;
	
	@Column(name = "icon_url")
	private String iconURL;
	
	@Column(name = "gif_url")
	private String gifurl;
	
	
	@Column(name = "is_video_url" ,columnDefinition = "tinyint default false")
	private boolean videoURLReq;

	@Column(name = "is_title",columnDefinition = "tinyint default false")
	private boolean titleReq;

	@Column(name = "is_screen_code",columnDefinition = "tinyint default false")
	private boolean screenCodeReq;
	
	@Column(name = "is_icon_url",columnDefinition = "tinyint default false")
	private boolean iconURLReq;
	
	@Column(name = "is_gif_url",columnDefinition = "tinyint default false")
	private boolean gifURLReq;
	

	
}
