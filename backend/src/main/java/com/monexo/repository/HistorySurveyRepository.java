package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.HistorySurveyData;

@Repository

public interface HistorySurveyRepository extends JpaRepository<HistorySurveyData, Integer>{

}
