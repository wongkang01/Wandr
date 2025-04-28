package com.example.Wandr.Models;

import java.io.Serializable;

public class User implements Serializable {
    private final String username;
    private final String uuid;

    public User(String username, String uuid) {
        this.username = username;
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public String getUuid() {
        return uuid;
    }
} 