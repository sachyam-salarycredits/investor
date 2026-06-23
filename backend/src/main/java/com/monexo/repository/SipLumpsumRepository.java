package com.monexo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.SipLumpsumData;

@Repository
public interface SipLumpsumRepository extends JpaRepository<SipLumpsumData, String> {

	@Query("select e from SipLumpsumData e where e.id =:id")
	SipLumpsumData findbyId(String id);
}
