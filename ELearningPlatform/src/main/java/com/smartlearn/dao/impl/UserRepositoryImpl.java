package com.smartlearn.dao.impl;

import com.smartlearn.dao.UserRepository;
import com.smartlearn.model.Admin;
import com.smartlearn.model.Student;
import com.smartlearn.model.Teacher;
import com.smartlearn.model.User;
import com.smartlearn.model.enums.UserRole;
import com.smartlearn.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, name, email, password_hash, role FROM users WHERE email = ?";
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String foundEmail = rs.getString("email");
                String hash = rs.getString("password_hash");
                UserRole role = UserRole.valueOf(rs.getString("role"));
                return Optional.of(buildUser(id, name, foundEmail, hash, role));
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot fetch user", ex);
        }
    }

    private User buildUser(int id, String name, String email, String hash, UserRole role) {
        return switch (role) {
            case ADMIN -> new Admin(id, name, email, hash);
            case TEACHER -> new Teacher(id, name, email, hash);
            case STUDENT -> new Student(id, name, email, hash);
        };
    }
}
