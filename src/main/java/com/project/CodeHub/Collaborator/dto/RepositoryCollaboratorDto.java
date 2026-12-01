package com.project.CodeHub.Collaborator.dto;

import com.project.CodeHub.Collaborator.model.RepositoryCollaborator.RepositoryPermission;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;

public class RepositoryCollaboratorDto {
	
	private repository repository;
	
	private Users user;
	
	private RepositoryPermission type;

	public repository getRepository() {
		return repository;
	}

	public void setRepository(repository repository) {
		this.repository = repository;
	}

	public Users getUser() {
		return user;
	}

	public void setUser(Users user) {
		this.user = user;
	}

	public RepositoryPermission getType() {
		return type;
	}

	public void setType(RepositoryPermission type) {
		this.type = type;
	}
	
	
	
}
