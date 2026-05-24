package com.smartlearn.model;

import com.smartlearn.model.enums.UserRole;

public class Teacher extends User {
    public Teacher(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, UserRole.TEACHER);
    }

    @Override
    public String dashboardTitle() {
        return "Teacher Dashboard";
    }
}
