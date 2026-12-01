package com.project.CodeHub.Collaborator.Services;

import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

import com.project.CodeHub.Collaborator.dto.CollaboratorRequestDto;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator.RepositoryPermission;
import com.project.CodeHub.Collaborator.repository.RepositoryCollaboratorRepo;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.repository.UserRepo;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

@Service
public class CollaboratorService {
	
	@Autowired
    private  repositoryRepo repo;
	@Autowired
    private  UserRepo userRepo;
	@Autowired
    private  RepositoryCollaboratorRepo collaboratorRepo;

    public CollaboratorService(repositoryRepo repo,UserRepo userRepo,
            RepositoryCollaboratorRepo collaboratorRepo) {
        this.repo=repo;
        this.userRepo=userRepo;
        this.collaboratorRepo=collaboratorRepo;
    }

    public ResponseEntity<String> add(Long id,Users owner,CollaboratorRequestDto request) {

        repository reposit=repo.findById(id).orElse(null);

        if(reposit==null) {
            return ResponseEntity.notFound().build();
        }

        if(reposit.getOwner().getId()!=owner.getId()) {
            return ResponseEntity.status(403).body("Only owner can add collaborators");
        }

        Users user=userRepo.findById(request.getUserId()).orElse(null);

        if(user==null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        if(user.getId()==owner.getId()) {
            return ResponseEntity.badRequest().body("You cannot add yourself");
        }

        if(collaboratorRepo.existsByUserAndRepo(user,reposit)) {
            return ResponseEntity.badRequest().body("User is already a collaborator");
        }

        RepositoryPermission permission;

        try {
            permission=RepositoryPermission.valueOf(request.getPermission().toUpperCase());
        }
        catch(Exception e) {
            return ResponseEntity.badRequest().body("Invalid permission");
        }

        RepositoryCollaborator collaborator=new RepositoryCollaborator();
        collaborator.setRepo(reposit);
        collaborator.setUser(user);
        collaborator.setType(permission);
        collaborator.setCreatedAt(LocalDateTime.now());

        collaboratorRepo.save(collaborator);

        return ResponseEntity.ok("Collaborator added successfully");
    }
}