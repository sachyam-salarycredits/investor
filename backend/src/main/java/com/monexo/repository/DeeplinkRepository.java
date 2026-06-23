package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.entity.Deeplink;

public interface DeeplinkRepository extends JpaRepository<Deeplink, Integer>{
	
	@Query("select d from Deeplink d where d.customerId = :customerId and d.pid = :pid and d.deep_link_value = :deep_link_value and d.c = :c")
	Deeplink findbyCustomerid(@Param("customerId")String customerId, @Param("pid")String pid, @Param("deep_link_value")String deep_link_value,@Param("c")String c);
}