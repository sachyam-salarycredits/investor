package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.PaymentLinkRedirectTable;

import feign.Param;

public interface PaymentLinkRedirectRepository extends JpaRepository<PaymentLinkRedirectTable, Integer> {

	@Query("select e.longUrl from PaymentLinkRedirectTable e where e.paymentKey =:paymentKey")
	String findByPaymentKey(@Param("paymentKey")String paymentKey);
}
