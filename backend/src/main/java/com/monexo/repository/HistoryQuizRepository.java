package com.monexo.repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.HistoryQuizData;

import feign.Param;

@Repository
public interface HistoryQuizRepository extends JpaRepository<HistoryQuizData, Integer>{

		
}
