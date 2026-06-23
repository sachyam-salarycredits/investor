package com.monexo.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.monexo.entity.DAOUser;

import feign.Param;



public interface UserDao extends CrudRepository<DAOUser, Integer> {
	
	DAOUser findByUsername(String username);

	@Query("SELECT e.tokenClear FROM DAOUser e WHERE e.username =:username")
	public Boolean getTokenClear(@Param("username") String username);
}