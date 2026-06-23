package com.monexo.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.SipToggle;

@Repository
public interface SipToggleRepository extends JpaRepository<SipToggle, Integer> {
	
	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId")
	SipToggle findByCustomerId(@Param("customerId") String customerId);

	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipEnable=:sipEnable and sipType =:sipType")
	SipToggle getByCustomerIdandSipType(@Param("customerId")String customerId,@Param("sipEnable")boolean sipEnable, @Param("sipType")String sipType);
	
	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipEnable=:sipEnable")
	SipToggle getByCustomerId(@Param("customerId")String customerId,@Param("sipEnable")boolean sipEnable);

	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipType =:sipType")
	SipToggle findBySipType(@Param("customerId") String customerId, @Param("sipType") String sipType);

	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipNum =:sipNum")
	SipToggle findBySipNum(@Param("customerId") String customerId, @Param("sipNum") String sipNum);
	
	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipType like %:sipType%")
	List<SipToggle> getListbySipType(@Param("customerId") String customerId, @Param("sipType") String sipType);
	
	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId and e.sipNum like %:sipNum%")
	List<SipToggle> getListbySipNum(@Param("customerId") String customerId, @Param("sipNum") String sipNum);
	
	@Query("SELECT e FROM SipToggle e WHERE e.customerId =:customerId")
	List<SipToggle> getListbyCustomerId(@Param("customerId") String customerId);
	
	@Query(nativeQuery = true, value="select * from monexo.sip_toggle e where e.customer_id = :customerId and e.sip_enable = true limit 1")
	SipToggle statusCheckSIP(@Param("customerId") String customerId);

//	@Query("select e.customerId from SipToggle e where pDate =:presDate and createDate < :startDate and sipEnable = true")
//	String[] findbyPresDate(@Param("presDate") int presDate, @Param("startDate") java.util.Date startDate);
}
