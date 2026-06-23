package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.AutoInvestment;
//import com.monexo.response.AutoInvestmentResponse;

@Repository
public interface AutoInvestmentRepository extends JpaRepository<AutoInvestment, Integer> {

	@Query(value = "SELECT e.customerId FROM AutoInvestment e WHERE e.customerId =:customerId and e.totalAmount > 0")
	String statusCheckAutoInvestment(@Param("customerId") String customerId);
	
	@Query(value = "SELECT e FROM AutoInvestment e WHERE e.customerId =:customerId and e.totalAmount > 0")
	AutoInvestment statusAutoInvestment(@Param("customerId") String customerId);
	
//	@Query("SELECT new com.monexo.response.AutoInvestmentResponse(Ai.totalAmount,Ai.conservetiveRisk,Ai.moderateRisk,Ai.highRisk,Ai.enable)FROM AutoInvestment Ai where customerId =:customerId")
//	AutoInvestmentResponse findByCustomerId(@Param("customerId") String customerId);
	
	
	@Query(value = "SELECT e FROM AutoInvestment e WHERE e.customerId =:customerId")
	AutoInvestment findAutoInvestmentByCustomerId(@Param("customerId") String customerId);
}	
