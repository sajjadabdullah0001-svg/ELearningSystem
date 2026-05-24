package com.smartlearn.model;

import com.smartlearn.model.enums.UserRole;

public class Student extends User {
    public Student(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, UserRole.STUDENT);
    }

    @Override
    public String dashboardTitle() {
        return "Student Dashboard";
    }
}
