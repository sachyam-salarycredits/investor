package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.BankDetails;
import com.monexo.entity.BankDetailsSave;
import com.monexo.response.BankAccountDetailsResponse;

@Repository
public interface BankDetailsSaveRepository extends JpaRepository<BankDetailsSave , Integer>{
		
	@Query("SELECT new  com.monexo.response.BankAccountDetailsResponse(bds.accountNumber,bds.bankName,bds.branchName,bds.ifscCode,bds.micrCode,bds.accountType,bds.address,bds.upiId) FROM BankDetailsSave as bds \r\n"
			+ " where bds.customerId= :customerId")
	BankAccountDetailsResponse getbankAccountDetails(@Param("customerId") String customerId);
	
	@Query(value = "select * from monexo.bank_details_save as bank \r\n"
			+ "where bank.customer_id =:cid ",nativeQuery = true)
	BankDetailsSave findByCustomerId(@Param("cid") String cid);
	
	@Query("SELECT e FROM BankDetails e WHERE e.ifscCode =:ifscCode")
	BankDetails getBankDetailsIfscCode(@Param("ifscCode") String ifscCode);
	
	
	@Query("SELECT e FROM BankDetailsSave e WHERE e.customerId =:cid")
	BankDetailsSave getByCid(@Param("cid") String cid);

}
