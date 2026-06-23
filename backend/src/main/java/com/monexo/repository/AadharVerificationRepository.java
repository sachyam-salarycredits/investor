package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.AadharVerificationDetails;
import com.monexo.response.AadharVerificationDetailsResponse;

@Repository
public interface AadharVerificationRepository extends JpaRepository<AadharVerificationDetails, Integer> {
	@Query(value = "select e.customerId from  AadharVerificationDetails e where e.customerId =:customerId")
	String checkAdhaar(@Param("customerId") String customerId);
	
	@Query(value = "SELECT new com.monexo.response.AadharVerificationDetailsResponse(av.fullName,av.dateOfBirth,av.gender,av.aadharCardNumber,av.address,av.facematch,av.facematchScore,av.profileImageUrl,av.aadharfrontImageUrl,av.aadharbackImageUrl) FROM AadharVerificationDetails av where customerId = :customerId")
	AadharVerificationDetailsResponse getAadharVerificationDetailsByAadhar(@Param("customerId") String customerId);

	@Query(value = "SELECT ae.aadhar_card_number FROM aadhar_verification_details ae where customer_id =:customerId", nativeQuery = true)
	String getAdhaarNumber(@Param("customerId") String customerId);
	
	@Query(value =" select e from  AadharVerificationDetails e where e.customerId =:customerId")
	AadharVerificationDetails getAadharVerificationDetailsByCustomerId(@Param("customerId") String customerId);
	
	
	@Query(value = "select e from  AadharVerificationDetails e where e.customerId =:customerId")
	AadharVerificationDetails checkAdhaarByFacmatch(@Param("customerId") String customerId);
}
