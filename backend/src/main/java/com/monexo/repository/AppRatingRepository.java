package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.AppRatingTable;

@Repository
public interface AppRatingRepository extends JpaRepository<AppRatingTable, String>{

}
