package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.ChequeDeposit;

import feign.Param;

@Repository
public interface ChequeDepositRepository extends JpaRepository<ChequeDeposit, Integer> {

	@Query("SELECT e FROM ChequeDeposit e WHERE e.customerId =:customerId")
	ChequeDeposit findByCustomerId(@Param("customerId") String customerId);

}
