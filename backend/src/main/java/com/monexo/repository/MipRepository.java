package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.Mip;

public interface MipRepository extends JpaRepository<Mip, Integer> {

	@Query(value = "SELECT customer_id FROM mip where customer_id= :customerId and mip_option_id is not null", nativeQuery = true)
	String statusCheckmip(@Param("customerId") String customerId);
	
	@Query(value = "SELECT e FROM Mip e where e.customerId= :customerId and e.mipOptionId is not null")
	Mip statusCheckmipV2(@Param("customerId") String customerId);

	@Query(value = "SELECT enable FROM mip where customer_id = :customerId", nativeQuery = true)
	Boolean getMipData(@Param("customerId") String customerId);

	@Query("SELECT e FROM Mip e WHERE e.customerId =:customerId")
	Mip findByCustomerId(@Param("customerId") String customerId);

//	@Query("SELECT new com.monexo.response.MipResponse(fm.mipPartnerId,fm.mipOptionId,fm.mipCauseId,fm.enable)from Mip fm where customerId = :customerId")
//	MipResponse getMipDetails(@Param("customerId") String customerId);

}
