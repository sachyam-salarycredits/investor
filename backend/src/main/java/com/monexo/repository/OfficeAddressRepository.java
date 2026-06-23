package com.monexo.repository;

import javax.transaction.Transactional;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.response.OfficeAddressResponse;

@Repository
public interface OfficeAddressRepository extends JpaRepository<OfficeAddress, Integer> {

	@Query(value = "SELECT new com.monexo.response.OfficeAddressResponse(oa.city,oa.department,oa.designation,oa.doorNo,oa.flatNo,oa.pincode,oa.state) FROM OfficeAddress as oa where customerId= :customerId")
	OfficeAddressResponse getOfficeAddress(@Param("customerId") String customerId);
	void save(ResidenceAddress addressResponse);

	@Query(value =" select e from  OfficeAddress e where e.customerId =:customerId")
	OfficeAddress getOfficeAddressByCustomerId(@Param("customerId") String customerId);
	
	
	@Modifying
	@Transactional
	@Query(value = "update office_address set city =:city,department =:department,designation =:designation,  door_no =:doorNo, flat_no =:flatNo,pincode =:pincode,state =:state where customer_id =:customerId", nativeQuery = true)
	void updateOfficeAddress(@Param("customerId") String customerId, @Param("city") String city,@Param("department") String department,@Param("designation") String designation,@Param("doorNo") String doorNo,@Param("flatNo") String flatNo,
			@Param("pincode") String pincode, @Param("state") String state);
}

