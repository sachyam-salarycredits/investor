package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.CustomerIDS;

@Repository
public interface CustomerIdRepository extends JpaRepository<CustomerIDS, String> {
}
