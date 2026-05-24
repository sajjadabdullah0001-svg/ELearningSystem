package com.smartlearn.service.impl;

import com.smartlearn.model.Course;
import com.smartlearn.service.TeacherService;
import com.smartlearn.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TeacherServiceImpl implements TeacherService {

    @Override
    public List<Course> getTeacherCourses(int teacherId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, title, description, teacher_id, category, level FROM courses WHERE teacher_id = ? ORDER BY id";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(new Course(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getInt("teacher_id"),
                            rs.getString("category"),
                            rs.getString("level")
                    ));
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load teacher courses", ex);
        }
        return courses;
    }

    @Override
    public int createCourse(int teacherId, String title, String description, String category, String level) {
        String sql = "INSERT INTO courses(title, description, teacher_id, category, level) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, teacherId);
            ps.setString(4, category);
            ps.setString(5, level);
            ps.executeUpdate();
            try (PreparedStatement idQuery = c.prepareStatement("SELECT last_insert_rowid()")) {
                try (ResultSet rs = idQuery.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : -1;
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot create course", ex);
        }
    }

    @Override
    public void deleteCourse(int teacherId, int courseId) {
        String sql = "DELETE FROM courses WHERE id = ? AND teacher_id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot delete teacher course", ex);
        }
    }

    @Override
    public int addLearningMaterial(int courseId, String topicName, String pdfPath, String videoLink, int durationMinutes) {
        String sql = "INSERT INTO lessons(course_id, title, content_type, content_path, pdf_path, video_link, duration) VALUES (?, ?, 'MIXED', ?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setString(2, topicName);
            ps.setString(3, pdfPath);
            ps.setString(4, pdfPath);
            ps.setString(5, videoLink);
            ps.setInt(6, durationMinutes);
            ps.executeUpdate();
            try (PreparedStatement idQuery = c.prepareStatement("SELECT last_insert_rowid()")) {
                try (ResultSet rs = idQuery.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : -1;
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot add learning material", ex);
        }
    }
}
