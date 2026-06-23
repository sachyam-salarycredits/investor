package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.pennydrop.PennyDropAPIResponse;
public interface PennyDropRepository extends JpaRepository<PennyDropAPIResponse, String> {
	
	@Query("SELECT e FROM PennyDropAPIResponse e WHERE e.customerRecordId =:customerRecordId ")
	PennyDropAPIResponse findByCustomerId(@Param("customerRecordId") String customerRecordId);

}
