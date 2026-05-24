package com.smartlearn.service.impl;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.smartlearn.model.Admin;
import com.smartlearn.model.Course;
import com.smartlearn.model.Student;
import com.smartlearn.model.Teacher;
import com.smartlearn.model.User;
import com.smartlearn.model.enums.UserRole;
import com.smartlearn.service.AdminService;
import com.smartlearn.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AdminServiceImpl implements AdminService {

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email, password_hash, role FROM users ORDER BY id";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String hash = rs.getString("password_hash");
                UserRole role = UserRole.valueOf(rs.getString("role"));
                users.add(switch (role) {
                    case ADMIN -> new Admin(id, name, email, hash);
                    case TEACHER -> new Teacher(id, name, email, hash);
                    case STUDENT -> new Student(id, name, email, hash);
                });
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load users", ex);
        }
        return users;
    }

    @Override
    public int createUser(String name, String email, String password, UserRole role) {
        String sql = "INSERT INTO users(name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        String hash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.setString(4, role.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot create user", ex);
        }
    }

    @Override
    public void deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot delete user", ex);
        }
    }

    @Override
    public int createCourse(String title, String description, int teacherId, String category, String level) {
        String sql = "INSERT INTO courses(title, description, teacher_id, category, level) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, teacherId);
            ps.setString(4, category);
            ps.setString(5, level);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot create course", ex);
        }
    }

    @Override
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT id, title, description, teacher_id, category, level FROM courses ORDER BY id";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Course(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getInt("teacher_id"),
                        rs.getString("category"),
                        rs.getString("level")
                ));
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load courses", ex);
        }
        return list;
    }

    @Override
    public void deleteCourse(int courseId) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot delete course", ex);
        }
    }
}
