
package com.monexo.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.FlyVideoEntity;

@Repository
public interface FlyVideoRepository extends JpaRepository<FlyVideoEntity, Integer>{
		
	@Query("SELECT e FROM FlyVideoEntity e WHERE e.flyId = :flyId")
	FlyVideoEntity getflyUrl(@Param("flyId") String flyId);
}
