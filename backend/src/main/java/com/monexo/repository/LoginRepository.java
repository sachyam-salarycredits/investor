package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.Login;

public interface LoginRepository extends JpaRepository<Login, Integer> {
	
	@Query("SELECT e FROM Login e WHERE e.phoneNumber =:phoneNumber")
	Login findByMobileNumber(@Param("phoneNumber") String phoneNumber);
}
	