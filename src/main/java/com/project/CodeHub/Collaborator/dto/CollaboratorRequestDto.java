package com.project.CodeHub.Collaborator.dto;

public class CollaboratorRequestDto {

    private Long userId;
    private String permission;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}