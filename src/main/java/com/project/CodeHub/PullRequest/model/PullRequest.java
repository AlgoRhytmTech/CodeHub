package com.project.CodeHub.PullRequest.model;

import java.time.LocalDateTime;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class PullRequest {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	private repository repository;
	
	@Column(nullable = false)
	private String sourceBranch;
	
	@Column(nullable = false)
	private String targetBranch;
	
	@Column(nullable = false)
	private String title;
	
	@Column(nullable = false)
	private String description;
	
	@ManyToOne
	private Users user;
	
	@Column(nullable = false)
	private LocalDateTime createdAt;
	
	@Enumerated(EnumType.STRING)
	private PullRequestStatus status;
	
	public enum PullRequestStatus{
		OPEN,MERGED,CLOSED
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public repository getRepository() {
		return repository;
	}

	public void setRepository(repository repository) {
		this.repository = repository;
	}

	public String getSourceBranch() {
		return sourceBranch;
	}

	public void setSourceBranch(String sourceBranch) {
		this.sourceBranch = sourceBranch;
	}

	public String getTargetBranch() {
		return targetBranch;
	}

	public void setTargetBranch(String targetBranch) {
		this.targetBranch = targetBranch;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Users getUser() {
		return user;
	}

	public void setUser(Users user) {
		this.user = user;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public PullRequestStatus getStatus() {
		return status;
	}

	public void setStatus(PullRequestStatus status) {
		this.status = status;
	}
	
	
	
}
