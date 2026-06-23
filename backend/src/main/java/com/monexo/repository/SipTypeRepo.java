package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.SipTypeData;

public interface SipTypeRepo extends JpaRepository<SipTypeData, Integer>{

	@Query("select e.SipType from SipTypeData e where isEnabled = true")
	List<String> getSiptype();

}
