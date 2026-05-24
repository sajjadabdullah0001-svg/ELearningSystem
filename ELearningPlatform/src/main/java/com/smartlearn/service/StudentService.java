package com.smartlearn.service;

import com.smartlearn.model.Course;
import com.smartlearn.model.LearningMaterial;
import com.smartlearn.model.StudentCertificate;
import java.util.List;

public interface StudentService {
    List<Course> getAllCourses();
    List<Course> getEnrolledCourses(int studentId);
    void enroll(int studentId, int courseId);
    void dropEnrollment(int studentId, int courseId);
    List<String> getEnrollmentsWithProgress(int studentId);
    String generateCertificate(int studentId, int courseId);
    List<StudentCertificate> getCertificateHistory(int studentId);
    void deleteCertificate(int studentId, int certificateId);
    List<LearningMaterial> getLearningMaterials(int studentId);
}
