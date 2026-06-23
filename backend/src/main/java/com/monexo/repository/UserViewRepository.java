package com.monexo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monexo.entity.UserDeatilsView;
@Repository
public interface UserViewRepository extends JpaRepository<UserDeatilsView ,String>{

}
