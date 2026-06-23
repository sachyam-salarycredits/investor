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

@Entity
@Getter
@Setter
@ToString
@Table(name = "VideoData")
public class VideoDataEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@Column(name = "video_type")
	private String videoType;

	@Column(name = "video_url")
	private String videoUrl;
	
	@Column(name = "thumbnail_url")
	private String ThumbnailUrl;
	
	@Column(name = "fly_id")
	private String flyId;
	
	@Column(name = "user_type")
	private String userType;

}
