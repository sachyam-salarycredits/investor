package com.monexo.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.HistoryQuizResponseEntity;

public interface HistoryQuizResponseRepository extends JpaRepository<HistoryQuizResponseEntity, Integer> {

}
