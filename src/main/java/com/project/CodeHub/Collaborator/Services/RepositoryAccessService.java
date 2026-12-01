package com.project.CodeHub.Collaborator.Services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.CodeHub.Collaborator.model.RepositoryCollaborator;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator.RepositoryPermission;
import com.project.CodeHub.Collaborator.repository.RepositoryCollaboratorRepo;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.model.repository.IsVisible;

import jakarta.servlet.http.HttpSession;

@Service
public class RepositoryAccessService {
	
	@Autowired
	private HttpSession session;
	@Autowired
	private RepositoryCollaboratorRepo collaboratorRepo;
	
	public String Access(repository repo) {
		if(repo.getVisiblity().equals(IsVisible.PUBLIC)) {
			return "Read";
		}
		else {
			if(session.getAttribute("loggedInUser")==null) {
				return "Not";
			}
			if(session.getAttribute("loggedInUser").equals(repo.getOwner())) {
				return "Write";
			}
			else {
				if(!collaboratorRepo.existsByUserAndRepo((Users) session.getAttribute("loggedInUser"),repo)) {
					return "Not";
				}
				RepositoryCollaborator collaborator=collaboratorRepo.findByUserAndRepo((Users) session.getAttribute("loggedInUser"),repo);
				if(collaborator.getType().equals(RepositoryPermission.Read)) {
					return "Read";
				}
				return "Write";
			}
		}
		
	}
	
}
