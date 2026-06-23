package com.monexo.repository;

import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.joda.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.UserDetails;
import com.monexo.response.UserDetailsResponse;

import feign.Param;

@Repository
public interface UserDetailRepository extends JpaRepository<UserDetails, Integer> {
	
	@Query("SELECT e FROM UserDetails e WHERE e.phoneNumber =:phoneNumber and (e.employee = false and e.partner = false) order by e.createDate asc")
	public List<UserDetails> getCustomerIdListByPhonenumber(@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT e FROM UserDetails e WHERE e.phoneNumber =:phoneNumber and (e.employee = true or e.partner = true) order by e.createDate asc")
	public List<UserDetails> getPartnerListByPhonenumber(@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT e FROM UserDetails e WHERE e.phoneNumber =:phoneNumber order by e.createDate asc")
	public List<UserDetails> getCustomerIdListByPhonenumberAndInverter(@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT e FROM UserDetails e WHERE e.phoneNumber =:phoneNumber and (e.partner = true or e.employee = true) order by e.createDate asc")
	public List<UserDetails> getCustomerIdListByPhonenumberAndPartner(@Param("phoneNumber") String phoneNumber);

	@Query("SELECT e.customerId FROM UserDetails e WHERE e.phoneNumber =:phoneNumber")
	public List<String> getCustomerListByPhonenumber(@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT e FROM UserDetails e WHERE e.panDetails.aadharNumber =:aadharNumber")
	UserDetails getUserByAadharNumber(@Param("aadharNumber") String aadharNumber);
	
	@Query("SELECT e FROM UserDetails e WHERE e.customerId =:customerId and e.firstTimeLogin = true")
	public UserDetails findByCustomerIdAndFirstTimeLogin(@Param("customerId") String customerId);

	@Query("SELECT e FROM UserDetails e WHERE e.customerId =:customerId")
	UserDetails findByCustomerId(@Param("customerId") String customerId);
	
	@Query("SELECT e.fullName FROM UserDetails e WHERE e.customerId =:customerId")
	String findNameByCustomerId(@Param("customerId") String customerId);
	
	@Query("SELECT e FROM UserDetails e WHERE e.customerId =:customerId and (e.employee = true or e.partner = true)")
	UserDetails findByReferCustomerId(@Param("customerId") String customerId);
	
	@Query("SELECT e FROM UserDetails e WHERE e.panDetails.pan =:panId")
	UserDetails findByPanId(@Param("panId") String panId);
	
	@Query("SELECT e.customerId FROM UserDetails e WHERE e.customerId =:customerId")
	String getcustomerid(@Param("customerId") String customerId);

	@Modifying
	@Transactional
	@Query(value = "update user_details set state_id =:stateId where customer_id =:customerId", nativeQuery = true)
	void updateState(@Param("customerId") String customerId, @Param("stateId") int stateId);
	
	
	@Modifying
	@Transactional
	@Query(value = "update user_details set aadhar_number =:aadharCardNumber where customer_id =:customerId", nativeQuery = true)
	void updateAdharnumber(@Param("customerId") String customerId, @Param("aadharCardNumber") String aadharCardNumber);

//		@Modifying
//		@Transactional
//		@Query(value = "update user_details set state =:state where customer_id =:customerId", nativeQuery = true)
//		void updateState(@Param("customerId") String customerId, @Param("state") int state);

	@Query(value = "select state_id from user_details where customer_id = :customerId", nativeQuery = true)
	public String getState(@Param("customerId") String customerId);

	@Query("SELECT new com.monexo.response.UserDetailsResponse(ud.customerId,ud.email,ud.phoneNumber,ud.fullName,ud.profileUrl,ud.aadharNumber) FROM UserDetails ud where customerId=:customerId")
	public UserDetailsResponse getProfileDetails(@Param("customerId") String customerId);


	@Query(value = "select profile_url from user_details where customer_id = :customerId", nativeQuery = true)
	public String getUserProfile(@Param("customerId") String customerId);
	
	@Modifying
	@Transactional
	@Query(value = "update user_details set profile_url =:profileImageUrl where customer_id =:customerId", nativeQuery = true)
	void updateProfileUrl(@Param("customerId") String customerId, @Param("profileImageUrl") String profileImageUrl);

	/*
	 * @Query(value =
	 * "select state_id from user_details where customer_id = :customerId",
	 * nativeQuery = true) public Integer getState(@Param("customerId") String
	 * customerId);
	 * 
	 * @Query("SELECT new com.monexo.response.UserDetailsResponse(ud.customerId,ud.email,ud.phoneNumber,ud.fullName,ud.profileUrl) FROM UserDetails ud where customerId=:customerId"
	 * ) public UserDetailsResponse getProfileDetails(@Param("customerId") String
	 * customerId);
	 * 
	 * @Query(value =
	 * "select profile_url from user_details where customer_id = :customerId",
	 * nativeQuery = true) public String getUserProfile(@Param("customerId") String
	 * customerId);
	 */

	@Query(value = "select e from UserDetails e where e.panDetails.pan =:pan and e.phoneNumber =:mobile")
	public UserDetails getUserByPanAndMobile(@Param("pan") String pan, @Param("mobile") String mobile);

	@Query(value = "SELECT pd.pan_id FROM pan_details pd join user_details ud on ud.pan_id = pd.pan_id\r\n"
			+ "where ud.customer_id = :customerId", nativeQuery = true)
	String getPanNumber(@Param("customerId") String customerId);
	
	@Query(value = "select e from UserDetails e where e.email =:email ")
	UserDetails getUserDetailsByEmail(@Param("email") String email);
	
	@Query(value = "select e.profileUrl from UserDetails e where e.customerId =:customerId ")
	String getProfileImageUrlByCid(@Param("customerId") String customerId);
	
	@Modifying
	@Transactional
	@Query(value = "UPDATE UserDetails set mediaSource =:mediaSource,campaign =:campaign,advId =:advId where customer_id =:customerId")
	void updateCSV(@Param("customerId") String customerId, @Param("mediaSource") String mediaSource,@Param("campaign") String campaign,@Param("advId") String advId);

	@Query("SELECT e FROM UserDetails e WHERE date(e.createDate) =:localDate and e.referBy =:cid")
	public List<UserDetails> findByWealtyReferId(@Param("cid") String cid, @Param("localDate") Date localDate);
	
	
	@Query(value = "select customer_id from flyy_refer_by_data where user_name =:userName", nativeQuery = true)
	public String findIdByUserName(@Param("userName") String userName);
	
	@Query("SELECT e.customerId FROM UserDetails e WHERE e.customerId =:customerId and date(e.createDate) >= '2020-01-01'")
	String getDeleqDetails(@Param("customerId") String customerId);

	@Query("select e.referBy from UserDetails e where e.customerId = :client_id")
	String findReferById(@Param("client_id")String client_id);
	
	@Query("select e.customerId from UserDetails e where e.customerId = :customer_id and e.partner = true")
	String findPartnerById(@Param("customer_id")String customer_id);
	
	
}
