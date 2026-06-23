package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.ResidenceAddress;
import com.monexo.response.ResidenceAddressResponse;

@Repository
public interface ResidenceAddressRepository extends JpaRepository<ResidenceAddress, Integer>{

	
	@Query("SELECT new com.monexo.response.ResidenceAddressResponse(ra.flatNo,ra.doorNo,ra.city,ra.pincode,ra.state) FROM ResidenceAddress ra where customerId= :customerId")
	ResidenceAddressResponse getResidenceAddress(@Param("customerId") String customerId);
	
	@Query(value =" select e from  ResidenceAddress e where e.customerId =:customerId")
	ResidenceAddress getResidenceAddressByCustomerId(@Param("customerId") String customerId);
}
