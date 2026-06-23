package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.VideoDataEntity;

@Repository
public interface VideoDataRepository extends JpaRepository<VideoDataEntity , Integer>{
	
	@Query(value = "select e from  VideoDataEntity e where e.videoType =:videoType")
	List<VideoDataEntity> getVideoByType(@Param("videoType") String videoType);
	
	@Query(value = "select e from  VideoDataEntity e where e.userType =:userType")
	List<VideoDataEntity> getVideoByUserType(@Param("userType") String userType);

}
