package com.project.CodeHub.Collaborator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.Collaborator.model.RepositoryCollaborator;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;

public interface RepositoryCollaboratorRepo extends JpaRepository<RepositoryCollaborator, Long> {

	boolean existsByUserAndRepo(Users user, repository repo);

	RepositoryCollaborator findByUserAndRepo(Users attribute, repository repo);
	
	List<RepositoryCollaborator> findAllByRepo(repository repository);

}
