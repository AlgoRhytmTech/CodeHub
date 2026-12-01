package com.project.CodeHub.commit.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.CodeHub.auth.model.Users;

import com.project.CodeHub.commit.dto.CommitRequestDto;
import com.project.CodeHub.commit.model.Commit;
import com.project.CodeHub.commit.repository.CommitRepo;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;


@Service
public class CommitService {

	@Autowired
	private repositoryRepo repo2;
	@Autowired
	private CommitRepo commitRepo;

	public String createCommit(CommitRequestDto dto, Users user) {
		if(!repo2.existsById(dto.getRepositoryId())) {
			return "Repository not found";
		}
		
		repository reposit=repo2.findById(dto.getRepositoryId()).orElseThrow();
		
		Commit commit=new Commit();
		commit.setCreatedAt(LocalDateTime.now());
		commit.setMessage(dto.getMessage());
		commit.setRepository(reposit);
		commit.setUser(user);
		commit.setCommitHash(UUID.randomUUID().toString());
		commit.setChangeType(dto.getChangeType());
		commit.setChangePath(dto.getChangePath());
		commit.setFilesChanged(dto.getFilesChanged());
		commit.setFoldersChanged(dto.getFoldersChanged());
		commit.setBranchName(dto.getBranchName());
		
		Optional<Commit> previousCommit =
		        commitRepo.findTopByRepository_IdOrderByCreatedAtDesc(reposit.getId());
		
		if(previousCommit.isPresent()) {
		    commit.setParentId(previousCommit.get().getId());
		}
		

		commitRepo.save(commit);
		
		return "";
	}
	
}
