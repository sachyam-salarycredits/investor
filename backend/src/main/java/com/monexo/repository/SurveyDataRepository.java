package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.QuizData;
import com.monexo.entity.SurveyData;


@Repository
public interface SurveyDataRepository extends JpaRepository<SurveyData , Integer> {
	
	@Query("SELECT e FROM SurveyData e WHERE e.userType =:userType")
	List<SurveyData> getSurveyDatabyUserType(@Param("userType")String userType);
	
	@Query("SELECT e FROM SurveyData e WHERE e.end_date=:end_date")
	List<SurveyData> getSurveyDatabyEndDate(@Param("end_date")String end_date);
	
	@Modifying
	@Query("delete from SurveyData e where e.end_date=:end_date")
	void deleteByEndDate(@Param("end_date") String end_date);
}
