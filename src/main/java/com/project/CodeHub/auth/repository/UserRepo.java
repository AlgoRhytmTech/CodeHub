package com.project.CodeHub.auth.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.model.Users.UserStatus;
import com.project.CodeHub.repository.model.repository;

public interface UserRepo extends JpaRepository<Users, Long>{


	boolean existsByEmail(String email);

	boolean existsByUserName(String userName);

	boolean existsByEmailOrUserName(String email, String input);

	Users findByEmailOrUserName(String email,String input);

	Users findByEmail(String input);

	Users findByUserName(String name);
	
	List<Users> findTop10ByStatusAndUserNameContainingIgnoreCase(
	        Users.UserStatus status, String keyword);

	
	
	
	
	
}
