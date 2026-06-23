package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.RedemptionConditionTable;

public interface RedemptionConditionRepository extends JpaRepository<RedemptionConditionTable, Integer> {

	@Query("select e.redeemDays from RedemptionConditionTable e where e.minAmount < :tftAmount and e.maxAmount >= :tftAmount ")
	int getRedemptionDays (@Param("tftAmount")double tftAmount);
}
