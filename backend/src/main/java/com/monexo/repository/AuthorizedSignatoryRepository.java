package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.AuthorizedSignatory;
import com.monexo.response.AuthorizedSignatoryResponse;

@Repository
public interface AuthorizedSignatoryRepository extends JpaRepository<AuthorizedSignatory, Integer> {

	@Query(value = "SELECT e.customerId FROM AuthorizedSignatory e WHERE e.customerId =:customerId")
	String statusCheckAuthorizedSignatory(@Param("customerId") String customerId);

	@Query(value = "SELECT new com.monexo.response.AuthorizedSignatoryResponse(e.authorizedSignatoryName,e.date,e.aadharNumber,e.fileUrl) FROM AuthorizedSignatory e where customerId= :customerId")
	AuthorizedSignatoryResponse getAuthorizedSignatoryBycustomerId(@Param("customerId") String customerId);
	
		
	@Query("SELECT e FROM AuthorizedSignatory e WHERE e.customerId =:customerId")
	AuthorizedSignatory findByCustomerId(@Param("customerId") String customerId);

}
