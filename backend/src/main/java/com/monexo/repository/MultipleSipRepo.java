package com.monexo.repository;

import java.time.LocalDate;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.dto.MultipleSIPMailDTO;
import com.monexo.entity.MultipleSip;
import com.monexo.entity.SipToggle;

@Repository
public interface MultipleSipRepo extends JpaRepository<MultipleSip, Integer>{

	@Query("select e from MultipleSip e where customerId =:customerId and sipType =:sipType")
	MultipleSip findbySipType(@Param("customerId") String customerId, @Param("sipType") String sipType);
	
	@Query("select e from MultipleSip e where customerId =:customerId and e.sipType like %:sipType%")
	List<MultipleSip> getListbySipType(@Param("customerId") String customerId, @Param("sipType") String sipType);
	
	@Query("select e from MultipleSip e where customerId =:customerId and sipNum =:sipNum")
	MultipleSip findbySipNum(@Param("customerId") String customerId, @Param("sipNum") String sipNum);

	@Query("select e from MultipleSip e where customerId =:customerId")
	List<MultipleSip> findbyCustomerId(@Param("customerId") String customerId);

	@Query("select e from MultipleSip e where presDate =:presDate and startDate < :startDate")
	List<MultipleSip> findByPresDate(@Param("presDate") int presDate, @Param("startDate") LocalDate startDate);
	
//	@Query("select e from MultipleSip e where customerId in :customerId")
//	List<MultipleSip> findByPresDate(@Param("customerId") String[] customerId);
	
	@Query("select count(e.customerId) from MultipleSip e where customerId =:customerId")
	int getSipCount(@Param("customerId") String customerId);
	
	
//	@Query("select * from MultipleSip m join"
//			+ "where m.presDate in (preDebtDay+1, preDebtDay+2) and status = 'submitted'")
	@Query(value="select new com.monexo.dto.MultipleSIPMailDTO(s.sipAmount, s.presDate, s.sipType,"
			+ " s.startDate, s.endDate, s.status, u.fullName, u.customerId, u.email)"
			+ " from MultipleSip s"
			+ " join  UserDetails u on u.customerId = s.customerId "
			+ " join  SipToggle st on st.customerId = s.customerId "
			+ "where s.presDate in :preDebtDay and s.status = 'submitted' and st.sipEnable = true")
	List<MultipleSIPMailDTO> getBypresdate(@Param("preDebtDay") int[] preDebtDay);

	@Modifying
	@Transactional
	@Query("update MultipleSip set status = 'matured' where customerId = :customerId and sipType = :sipType")
	void updateSIP(@Param("customerId") String customerId, @Param("sipType") String sipType);
//	@Query("update MultipleSip set status = 'matured' where customerId in :customerId and sipType in :sipType")
//	void updateSIP(@Param("customerId") List<String> customerId, @Param("sipNum") List<String> sipNum);
}
