package com.monexo.repository;

import java.util.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.FundsTransfer;

public interface FundsTransferRepository extends JpaRepository<FundsTransfer, Integer> {

	@Query(value = "select * FROM funds_transfer where customer_id= :customerId", nativeQuery = true)
	FundsTransfer statusCheckFundTransfer(@Param("customerId") String customerId);
	

	@Query("SELECT e FROM FundsTransfer e WHERE e.customerId =:customerId")
	FundsTransfer findFundsTransferByCustomerId(@Param("customerId") String customerId);

	@Query("SELECT e.createDate FROM FundsTransfer e WHERE e.customerId =:customerId")
	Date getFirstfundDate(@Param("customerId") String customerId);
	
}