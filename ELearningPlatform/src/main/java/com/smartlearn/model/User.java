package com.smartlearn.model;

import com.smartlearn.model.enums.UserRole;
import com.smartlearn.model.interfaces.Authenticatable;
import com.smartlearn.model.interfaces.DashboardRenderable;

public abstract class User implements Authenticatable, DashboardRenderable {
    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private UserRole role;

    protected User(int id, String name, String email, String passwordHash, UserRole role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public boolean canLogin() {
        return email != null && !email.isBlank() && passwordHash != null && !passwordHash.isBlank();
    }
}
