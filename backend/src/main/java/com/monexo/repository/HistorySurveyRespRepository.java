package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.HistorySurveyResponseEntity;

@Repository
public interface HistorySurveyRespRepository extends JpaRepository<HistorySurveyResponseEntity, Integer>{

}
