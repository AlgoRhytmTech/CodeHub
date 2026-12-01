package com.project.CodeHub.Collaborator.model;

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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


@Entity
@Table(
	    uniqueConstraints = {
	        @UniqueConstraint(
	            columnNames = {"repository_id", "user_id"}
	        )
	    }
	)
public class RepositoryCollaborator {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JoinColumn(nullable = false)
	private repository repo;
	@ManyToOne
	@JoinColumn(nullable = false)
	private Users user;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
		private RepositoryPermission type;
		
		public enum RepositoryPermission {
			Read,Write
		}
	@Column(nullable = false)
	private LocalDateTime createdAt;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public repository getRepo() {
		return repo;
	}
	public void setRepo(repository repo) {
		this.repo = repo;
	}
	public Users getUser() {
		return user;
	}
	public void setUser(Users user) {
		this.user = user;
	}
	public RepositoryPermission  getType() {
		return type;
	}
	public void setType(RepositoryPermission  type) {
		this.type = type;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	
	
	
	
}
