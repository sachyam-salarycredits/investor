package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.BankDetails;

@Repository
public interface BankDetailRepository extends JpaRepository<BankDetails, String>{

}
