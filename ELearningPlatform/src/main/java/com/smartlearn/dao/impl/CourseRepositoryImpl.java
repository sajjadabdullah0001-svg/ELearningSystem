package com.smartlearn.dao.impl;

import com.smartlearn.dao.CourseRepository;
import com.smartlearn.model.Course;
import com.smartlearn.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CourseRepositoryImpl implements CourseRepository {

    @Override
    public List<Course> findAll() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, title, description, teacher_id, category, level FROM courses ORDER BY id";
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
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
            return courses;
        } catch (Exception ex) {
            throw new RuntimeException("Cannot fetch courses", ex);
        }
    }
}
