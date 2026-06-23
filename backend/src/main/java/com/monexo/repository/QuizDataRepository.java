package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.monexo.entity.QuizData;


@Repository
public interface QuizDataRepository extends JpaRepository<QuizData, Integer> {
	
	@Query("SELECT e FROM QuizData e WHERE e.userType =:userType")
	List<QuizData> getQuizDatabyUserType(@Param("userType")String userType);
	
	@Query("SELECT e FROM QuizData e WHERE e.end_date=:end_date")
	List<QuizData> getQuizDatabyEndDate(@Param("end_date")String end_date);
	
	@Modifying
	@Query("delete from QuizData e where e.end_date=:end_date")
	void deleteByEndDate(@Param("end_date") String end_date);

}
