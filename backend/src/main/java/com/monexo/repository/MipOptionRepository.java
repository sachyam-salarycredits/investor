package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.MipOption;

import feign.Param;

public interface MipOptionRepository extends JpaRepository<MipOption, Integer>{

	@Query("SELECT e FROM MipOption e WHERE e.id =:id")
	MipOption getById(@Param("id") int id);
}
