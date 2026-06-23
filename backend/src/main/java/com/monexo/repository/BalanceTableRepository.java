package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.BalanceTable;

public interface BalanceTableRepository extends JpaRepository<BalanceTable, String> {

	@Query("select e from BalanceTable e where e.customer_id = :customer_id and e.totalFundsTransferred = :ift and e.availableBalance = :balance and liveLoans = :liveLoans and marketMaker = :marketMaker")
	BalanceTable findByCustId(@Param("customer_id")String customer_id,@Param("ift")double ift,@Param("balance")double balance,@Param("liveLoans")int liveLoans, @Param("marketMaker") Boolean marketMaker);

//	@Query("select e.totalFundsTransferred from BalanceTable e where e.customer_id = :customer_id")
//	double getTFT(@Param("customer_id")String customerId);
}
