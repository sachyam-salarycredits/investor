package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.Webhook;

import feign.Param;

public interface WebhookRepository extends JpaRepository<Webhook ,Long>{

	@Query("SELECT e FROM Webhook e WHERE e.orderId =:orderId")
	Webhook findByOrderId(@Param("orderId") String orderId);
}
