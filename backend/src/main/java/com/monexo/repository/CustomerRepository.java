package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.ScreenState;

@Repository
public interface CustomerRepository extends JpaRepository<ScreenState, Integer>  {

}
