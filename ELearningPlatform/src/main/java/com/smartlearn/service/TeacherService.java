package com.smartlearn.service;

import com.smartlearn.model.Course;
import java.util.List;

public interface TeacherService {
    List<Course> getTeacherCourses(int teacherId);
    int createCourse(int teacherId, String title, String description, String category, String level);
    void deleteCourse(int teacherId, int courseId);
    int addLearningMaterial(int courseId, String topicName, String pdfPath, String videoLink, int durationMinutes);
}
