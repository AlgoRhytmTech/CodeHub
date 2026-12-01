package com.project.CodeHub.repository.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.model.repository.IsVisible;

public interface repositoryRepo extends JpaRepository<repository, Long> {

	

	List<repository> findAllByOwner(Users users);

	repository findAllById(Long id);

	List<repository> findByOwner(Users user);

	List<repository> findTop5ByOwnerOrderByCreatedAtDesc(Users user);

	List<repository> findByOwnerAndVisiblity(Users user, IsVisible public1);

	boolean existsByNameAndOwner(String name, Users owner);


}
