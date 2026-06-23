package com.monexo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.monexo.entity.SalesForceStatusRespectToTable;

import feign.Param;

public interface SalesForceStatusRespectToTableRepository extends JpaRepository<SalesForceStatusRespectToTable, Integer>{

	@Query("SELECT e FROM SalesForceStatusRespectToTable e WHERE e.customerId =:customerId and pamymentTable =:pamymentTableName" )
	SalesForceStatusRespectToTable getByCustomerIdAndTableName(@Param("customerId") String customerId,@Param("pamymentTableName") String pamymentTableName);
	
	@Query("SELECT e FROM SalesForceStatusRespectToTable e WHERE e.customerId =:customerId")
	List<SalesForceStatusRespectToTable> getListByCustomerId(@Param("customerId") String customerId);
	@Query("SELECT e FROM SalesForceStatusRespectToTable e WHERE e.salesforcePush =:salesforcePush")
	List<SalesForceStatusRespectToTable> getListBySalesforcePush(@Param("salesforcePush") boolean salesforcePush);
	
	@Query("SELECT e FROM SalesForceStatusRespectToTable e WHERE e.salesforcePush =:salesforcePush and e.pamymentTable =:paymentTable")
	List<SalesForceStatusRespectToTable> getListBySalesforcePushByPaymentTable(@Param("salesforcePush") boolean salesforcePush,@Param("paymentTable") String paymentTable);
	
	@Query("SELECT e FROM SalesForceStatusRespectToTable e LEFT JOIN Sip s on s.customerRecordId = e.customerId where e.salesforcePush =:salesforcePush and e.pamymentTable =:paymentTable and s.mandate <> NULL")
	List<SalesForceStatusRespectToTable> getListBySalesforcePushBySIP(@Param("salesforcePush") boolean salesforcePush,@Param("paymentTable") String paymentTable);
	
}
