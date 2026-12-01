package com.project.CodeHub.commit.model;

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
public class Commit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 255)
    private String message;

    @Column(nullable = false, length = 40, unique = true)
    private String commitHash;

    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private String changePath;
    @Column(nullable = false)
    private String changeType;
    @Column(nullable = false)
    private Long filesChanged;
    @Column(nullable = false)
    private Long foldersChanged;
    @Column(nullable = false)
    private String branchName;
    

    @ManyToOne
    private Users user;

    @ManyToOne
    private repository repository;

    private Long parentId;


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCommitHash() {
        return commitHash;
    }

    public void setCommitHash(String commitHash) {
        this.commitHash = commitHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public repository getRepository() {
        return repository;
    }

    public void setRepository(repository repository) {
        this.repository = repository;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

	public String getChangePath() {
		return changePath;
	}

	public void setChangePath(String changePath) {
		this.changePath = changePath;
	}

	public String getChangeType() {
		return changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public Long getFilesChanged() {
		return filesChanged;
	}

	public void setFilesChanged(Long filesChanged) {
		this.filesChanged = filesChanged;
	}

	public Long getFoldersChanged() {
		return foldersChanged;
	}

	public void setFoldersChanged(Long folderChanged) {
		this.foldersChanged = folderChanged;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
    
    
}