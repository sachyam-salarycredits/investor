package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.FlyyReferByData;

@Repository
public interface FlyyReferByDataRepository extends JpaRepository<FlyyReferByData, Integer> {

	@Query("SELECT e FROM FlyyReferByData e WHERE e.userName = :userName")
	FlyyReferByData findByuserName(@Param("userName") String userName);

}
