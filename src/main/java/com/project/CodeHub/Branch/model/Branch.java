package com.project.CodeHub.Branch.model;

import java.time.LocalDateTime; 

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Branch {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	private repository repository;
	@ManyToOne
	private Users user;
	@Column(nullable = false)
	private String branchName;
	
	@Column(nullable = false)
	private LocalDateTime createdAt;
	
	
	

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

	public Users getUser() {
		return user;
	}

	public void setUser(Users user) {
		this.user = user;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	
}
