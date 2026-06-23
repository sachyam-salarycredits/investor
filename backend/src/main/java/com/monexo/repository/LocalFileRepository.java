package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.FileForLocal;
@Repository
public interface LocalFileRepository extends  JpaRepository<FileForLocal, String> {

	@Query(value ="select upload_urltoall from  local_file", nativeQuery = true)
	String getUrl();
}
