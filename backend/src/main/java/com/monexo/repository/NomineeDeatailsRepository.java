package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.NomineeDetails;

@Repository
public interface NomineeDeatailsRepository extends JpaRepository<NomineeDetails, Integer> {

	@Query(value = "SELECT customer_id FROM nominee_details where customer_id=:customerId", nativeQuery = true)
	String statusCheckNominee(@Param("customerId") String customerId);
	

	@Query("SELECT e FROM NomineeDetails e WHERE e.customerId =:customerId")
	NomineeDetails getNomineeDetailsByCustomerId(@Param("customerId") String customerId);
	
	



}
