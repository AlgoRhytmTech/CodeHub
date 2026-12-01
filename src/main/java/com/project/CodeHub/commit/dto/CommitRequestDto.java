package com.project.CodeHub.commit.dto;



public class CommitRequestDto {

	private String message;
    private long repositoryId;
    private String changePath;
    private String changeType;
    private Long filesChanged;
    private Long foldersChanged;
    private String branchName;
    
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public long getRepositoryId() {
		return repositoryId;
	}
	public void setRepositoryId(long repositoryId) {
		this.repositoryId = repositoryId;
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
