package com.smartlearn.service;

import com.smartlearn.model.Course;
import com.smartlearn.model.User;
import com.smartlearn.model.enums.UserRole;
import java.util.List;

public interface AdminService {
    List<User> getAllUsers();
    int createUser(String name, String email, String password, UserRole role);
    void deleteUser(int userId);
    int createCourse(String title, String description, int teacherId, String category, String level);
    List<Course> getAllCourses();
    void deleteCourse(int courseId);
}
