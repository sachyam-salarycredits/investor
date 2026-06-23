package com.monexo.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.QuizResponseEntity;

@Repository
public interface QuizResponseRepository extends JpaRepository<QuizResponseEntity, Integer> {
	
	@Query("SELECT e FROM QuizResponseEntity e WHERE e.endDate = :endDate and e.userType =:userType")
	List<QuizResponseEntity> getQuizRespData(@Param("endDate") String endDate,@Param("userType")String userType);
	
	@Query("SELECT e FROM QuizResponseEntity e WHERE e.endDate = :endDate")
	List<QuizResponseEntity> getQuizRespData(@Param("endDate") String endDate);
	
	@Query("SELECT e FROM QuizResponseEntity e WHERE e.customer_id = :customer_id and e.userType =:userType")
	List<QuizResponseEntity> getQuizAnswered(@Param("customer_id") String customer_id,@Param("userType")String userType);

	@Modifying
	@Query("DELETE FROM QuizResponseEntity e WHERE e.endDate = :endDate")
	Integer deleteByEndDate(@Param("endDate")String endDate);
	
	


}
