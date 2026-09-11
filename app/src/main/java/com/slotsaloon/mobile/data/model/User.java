package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class User implements Serializable {
    public String id;
    public String name;
    public String email;
    public String phone;
    public UserRole role;
    public String avatarUrl;
    public long createdAt;

    public User() {}

    public User(String id, String name, String email, String phone, UserRole role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
    }
}
