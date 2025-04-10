package com.example.Wandr.Models;

public class UserSearchItem {
    private String uuid;
    private String username;
    private String profilePicture;

    public UserSearchItem(String uuid, String username, String profilePicture) {
        this.uuid = uuid;
        this.username = username;
        this.profilePicture = profilePicture;
    }

    public String getUuid() {
        return uuid;
    }

    public String getUsername() {
        return username;
    }

    public String getProfilePicture() {
        return profilePicture;
    }
} 