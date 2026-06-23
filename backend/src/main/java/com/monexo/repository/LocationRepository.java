package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.LocationData;

@Repository
public interface LocationRepository extends JpaRepository<LocationData, String>{

}
