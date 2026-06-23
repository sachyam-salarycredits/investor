package com.monexo.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monexo.entity.MultipleSip;
import com.monexo.entity.sip.Sip;
import com.monexo.response.Dateresponce;
import com.monexo.response.SipResponse;

@Repository
public interface SipRepository extends JpaRepository<Sip, String> {

	
	@Query(value ="SELECT new com.monexo.response.SipResponse(ds.amount_maximum,ds.debtor_agent_code,ds.debtor_account_name,ds.debtor_account_number,ds.debtor_email,sp.customerRecordId,sp.month_duration) FROM NachDebitSip ds join Sip sp\r\n" + 
			"on sp.customerRecordId=ds.id\r\n" + 
			"where sp.customerRecordId =:customerId")
	SipResponse getSipData(@Param("customerId") String customerId);
	
	
	@Query(value ="SELECT e from Sip e where e.customerRecordId=:customerRecordId")
	Sip getSipByCustomerId(@Param("customerRecordId") String customerRecordId);
	
	@Query(value ="select e.status from Sip e where id =:source_id and e.client_secret =:client_secret and e.livemode =:livemode")
	String getStatusBySourceIdAndclientSecretAndLiveMode(@Param("source_id") String source_id,@Param("client_secret") String client_secret,@Param("livemode") boolean livemode);

	@Query(value ="select e from Sip e where id =:source_id and e.client_secret =:client_secret")
	Sip getCustomerBySourceIdAndclientSecret(@Param("source_id") String source_id,@Param("client_secret") String client_secret);
	
	@Query(value ="select e.status from Sip e where e.customerRecordId =:customerRecordId")
	String getStatusByCustomerId(@Param("customerRecordId") String customerRecordId);
	
	
	
	@Query("SELECT new com.monexo.response.Dateresponce(nd.date_first_collection,nd.date_final_collection )FROM Sip ds join NachDebitSip nd \r\n" + 
			"on nd.id =ds.customerRecordId \r\n" + 
			"where ds.customerRecordId =:customerId")
	Dateresponce findByCustomerId(@Param("customerId") String customerId);
	
	
	@Modifying
	@Transactional
	@Query(value = "update sip set month_duration =:months where customer_record_id =:customerId", nativeQuery = true)
	void updatemonthduretaion(@Param("customerId") String customerId, @Param("months") String months);
	
	@Query("select new com.monexo.entity.MultipleSip(s.customerRecordId, n.date_first_collection, n.date_final_collection,\r\n"
			+ "s.month_duration, s.status, s.sipType, n.amount_maximum, s.pDate, s.id, s.customer, s.bank_account,\r\n"
			+ " s.mandate, s.client_secret, o.MndtId, o.MndtReqId, o.NPCI_RefMsgId, s.sipNum) FROM Sip s \r\n"
			+ "left join NachDebitSip n on s.customerRecordId = n.customerRecordId\r\n"
			+ "left join OrgnlMsgInfSip o on s.customerRecordId = o.customerRecordId\r\n"
			+ "where s.status = 'submitted' and s.sipType is null order by n.date_first_collection asc")
	List<MultipleSip> findAllSip();
}
