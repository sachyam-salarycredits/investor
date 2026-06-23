package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.ApiLogs;

@Repository
public interface ApiLogsRepository extends JpaRepository<ApiLogs, Integer>{
	
	
	@Query("SELECT e FROM ApiLogs e WHERE e.createDate BETWEEN :startDate AND :endDate and e.apiType = :apiType")
    List<ApiLogs> getApiLogsByApiType(@Param("startDate") Date startDate,@Param("endDate") Date endDate,@Param("apiType") String apiType);

    @Query("SELECT e FROM ApiLogs e WHERE e.createDate BETWEEN :startDate AND :endDate and e.apiType = :apiType and e.result = :result")
    List<ApiLogs> getApiLogsByApiTypeAndResult(@Param("startDate") Date startDate,@Param("endDate") Date endDate,@Param("apiType") String apiType,@Param("result") Boolean result);

}
