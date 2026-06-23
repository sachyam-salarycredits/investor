package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.UPILog;


@Repository
public interface UPILogRepo extends JpaRepository<UPILog, Long>{

	@Query("SELECT e FROM UPILog e WHERE e.CustomerId=:CustomerId")
	UPILog getLogByCid(@Param("CustomerId") String CustomerId);
	
}
