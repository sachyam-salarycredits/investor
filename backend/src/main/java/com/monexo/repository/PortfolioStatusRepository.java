
package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.monexo.entity.PortfolioStatus;

public interface PortfolioStatusRepository extends JpaRepository<PortfolioStatus, Integer> {
	
}
