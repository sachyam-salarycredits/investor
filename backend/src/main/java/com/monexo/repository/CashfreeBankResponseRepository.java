package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.CashfreeBankResponse;

@Repository
public interface CashfreeBankResponseRepository extends JpaRepository<CashfreeBankResponse, Integer>{

	CashfreeBankResponse findByCustomerId(String cid);

	@Query("select c.customerId from CashfreeBankResponse c where c.validCount = 2 and c.lastUpdate between :startDate and :endDate")
	List<String> getAtmptExceeded(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
