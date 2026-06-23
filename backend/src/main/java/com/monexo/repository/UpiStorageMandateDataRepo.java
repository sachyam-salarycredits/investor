package com.monexo.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.UpiStorageMandateData;

@Repository
public interface UpiStorageMandateDataRepo extends JpaRepository<UpiStorageMandateData , Integer>{
	
	@Query("SELECT e FROM UpiStorageMandateData e WHERE e.custRefId =:custRefId")
	UpiStorageMandateData getUserByCustRefId(@Param("custRefId") String custRefId);
	
	@Query("SELECT e FROM UpiStorageMandateData e WHERE e.customerId =:customerId")
	UpiStorageMandateData getUserByCustomerId(@Param("customerId") String customerId);
		
	@Query("SELECT e FROM UpiStorageMandateData e WHERE e.resdec =:resdec and e.presentationOn = :presentationOn")
	List<UpiStorageMandateData> getExecuteListbyApproved(@Param("resdec")String resdec,@Param("presentationOn") int presentationOn);
	
	@Query("SELECT e FROM UpiStorageMandateData e WHERE e.resdec =:resdec and e.notificationDate = :notificationDate")
	List<UpiStorageMandateData> getNotifyListbyApproved(@Param("resdec")String resdec,@Param("notificationDate") int notificationDate);
}
