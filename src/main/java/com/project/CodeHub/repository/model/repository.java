package com.project.CodeHub.repository.model;

import java.time.LocalDateTime; 

import com.project.CodeHub.auth.model.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class repository {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@Column(nullable = false,length = 255)
	private String name;
	
	@ManyToOne
	private Users owner;
	
	private String path;
	@Column(nullable = false)
	private LocalDateTime createdAt;
	
	@Enumerated(EnumType.STRING)
	private IsVisible visiblity ;
	
	public enum IsVisible{
		PUBLIC,PRIVATE
	}
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Users getOwner() {
		return owner;
	}
	public void setOwner(Users owner) {
		this.owner = owner;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public IsVisible getVisiblity() {
		return visiblity;
	}
	public void setVisiblity(IsVisible visiblity) {
		this.visiblity = visiblity;
	}
	
	
	
	
}
