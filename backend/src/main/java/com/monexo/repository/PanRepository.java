package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.PanDetails;
import com.monexo.request.UpdateRequest;
import com.monexo.response.ResponsePan;

import feign.Param;

@Repository
public interface PanRepository extends JpaRepository<PanDetails, String> {
	
	@Query(value ="select * from pan_details where customer_id = :customerId", nativeQuery = true)
	public PanDetails getpandetailsofCustomer(@Param("customerId") String customerId);
	
	
	@Query(value = "select e from PanDetails e where e.pan =:pan and e.dob is not null")
	PanDetails getPanDetailsByPanNumber(@Param("pan") String pan);
	

	@Query(value = "select e from PanDetails e where e.pan =:pan")
	PanDetails getPanDetailsByPan(@Param("pan") String pan);
	
	
	@Query(value = "select * from pan_details e where e.pan_id =:pan and e.dob=:dob", nativeQuery =true)
	PanDetails getPanDetailsByPanNumberandDob(@Param("pan") String pan,@Param("dob")String dob);
	
	
	@Query(value = "select e from PanDetails e where e.pan =:pan and e.mobile =:mobile")
	PanDetails getPanDetailsByPanNumberAndMobile(@Param("pan") String pan,@Param("mobile") String mobile);
	
	@Query(value = "select e from PanDetails e where e.email =:email ")
	PanDetails getPanDetailsByEmail(@Param("email") String email);

//	@Query(value = "select e.otp from PanDetails e where  e.mobile =:mobile and e.pan =:pan")
//	String getOtpByMobileAndPan(@Param("mobile") String mobile,@Param("pan") String pan);
	

	@Query("SELECT new com.monexo.response.ResponsePan(pd.mobile,pd.email) FROM UserDetails ud join PanDetails pd on ud.panDetails = pd.pan \r\n"
			+ "where ud.customerId = :customerId")
	ResponsePan  getPanAndMobile(@Param("customerId") String customerId);


	public void save(UpdateRequest request);

	@Query(value ="select * from pan_details where is_registered =:isRegistered and date(create_date) =:createDate", nativeQuery = true)
	List<PanDetails> findByFlag(@Param("isRegistered") boolean isRegistered,@Param("createDate") String createDate);
}
