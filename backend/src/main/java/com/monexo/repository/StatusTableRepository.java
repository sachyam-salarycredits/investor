package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.StatusTable;

import feign.Param;

@Repository
public interface StatusTableRepository extends JpaRepository<StatusTable, Integer> {
	
	@Query("SELECT e FROM StatusTable e WHERE e.customerId =:customerId")
	StatusTable findByCustomerId(@Param("customerId") String customerId);

}
