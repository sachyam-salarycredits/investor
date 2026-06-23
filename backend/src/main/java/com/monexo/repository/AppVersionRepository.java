package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.AppVersion;

@Repository
public interface AppVersionRepository extends  JpaRepository<AppVersion, Integer> {

	@Query(value = "SELECT e.callSupport FROM AppVersion as e WHERE e.os= 'ios' and e.appType = 'invester'")
	String  getCallSupportNumber();
	
	@Query(value = "SELECT e FROM AppVersion as e WHERE e.appType = :appType")
	List<AppVersion>  getAppVer(@Param("appType") String appType);
}
