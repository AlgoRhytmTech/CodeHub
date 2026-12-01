package com.project.CodeHub.auth.dto;

public class UserSearchDto {
	
	 private long id;
	 
	 private String userName;
	 
	 private String displayName;

	 public UserSearchDto(long id, String userName, String displayName) {
	        this.id = id;
	        this.userName = userName;
	        this.displayName = displayName;
	  }

	 public long getId() {
		 return id;
	 }

	 public void setId(long id) {
		 this.id = id;
	 }

	 public String getUserName() {
		 return userName;
	 }

	 public void setUserName(String userName) {
		 this.userName = userName;
	 }

	 public String getDisplayName() {
		 return displayName;
	 }

	 public void setDisplayName(String displayName) {
		 this.displayName = displayName;
	 }
	 
	 
	
	
}
