package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.SurveyResponseEntity;

@Repository
public interface SurveyResponseRepository extends JpaRepository<SurveyResponseEntity, Integer> {

	@Query("SELECT e FROM SurveyResponseEntity e WHERE e.endDate = :endDate and e.userType =:userType")
	List<SurveyResponseEntity> getSurveyRespData(@Param("endDate") String endDate,@Param("userType")String userType);
	
	@Query("SELECT e FROM SurveyResponseEntity e WHERE e.endDate = :endDate")
	List<SurveyResponseEntity> getSurveyRespData(@Param("endDate") String endDate);
	
	@Query("SELECT e FROM SurveyResponseEntity e WHERE e.customer_id = :customer_id and e.userType =:userType")
	List<SurveyResponseEntity> getSurveyAnswered(@Param("customer_id") String customer_id,@Param("userType")String userType);

	@Modifying
	@Query("delete from SurveyResponseEntity e where e.endDate=:endDate")
	Integer deleteByEndDate(@Param("endDate")String endDate);



}
