package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.ScreenState;

import feign.Param;

public interface ScreenStateRepository extends JpaRepository<ScreenState, Integer>{
	
	
	@Query("SELECT e FROM ScreenState e WHERE e.state =:state")
	ScreenState findByState(@Param("state") Integer state);
}
