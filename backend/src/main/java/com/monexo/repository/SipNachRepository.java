package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monexo.dto.NachResponseMailDTO;
import com.monexo.entity.SipNachResponse;

public interface SipNachRepository extends JpaRepository<SipNachResponse, Integer>{

	@Query("select count(e) from SipNachResponse e where umrnNumber = :mndtId and status='REALISED'")
	int getInstallmentpaid(@Param("mndtId") String mndtId);

	@Query(value = "SELECT new com.monexo.dto.NachResponseMailDTO(sn.sipAmount, sn.transactionDate, sn.status,"
			+ " u.fullName, u.email, m.sipType) FROM SipNachResponse sn join MultipleSip m on sn.umrnNumber = m.MndtId join"
			+ " UserDetails u on sn.customerId = u.customerId where sn.createDate =:createDate")
	List<NachResponseMailDTO> getNachresponseData(@Param("createDate") Date createDate);
}