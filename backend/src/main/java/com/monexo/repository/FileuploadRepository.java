package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.FileUploads;

@Repository
public interface FileuploadRepository  extends JpaRepository<FileUploads, Integer>{

	@Query(value = "SELECT e.customerId FROM FileUploads e WHERE e.customerId =:customerId")
	String findByCustomerId(@Param("customerId")String customerId);
	
	
}
