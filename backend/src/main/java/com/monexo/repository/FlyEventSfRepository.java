package com.monexo.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.FlyEventSfEntity;


@Repository
public interface FlyEventSfRepository extends JpaRepository<FlyEventSfEntity, Integer> {
	
	@Query("SELECT e FROM FlyEventSfEntity e WHERE e.flag = false ")
    List<FlyEventSfEntity> getAllFlyData();

	@Modifying
	@Transactional
	@Query(value = "UPDATE FlyEventSfEntity set flag =:flag where id =:id and cid=:cid")
	void updateflag(@Param("cid") String cid, @Param("id") int id , @Param("flag") boolean flag);
	
	@Query("SELECT e FROM FlyEventSfEntity e WHERE e.flag = true and createdDate=:createdDate")
    List<FlyEventSfEntity> getAllFlyDataTest(@Param("createdDate") String createdDate);
	
}