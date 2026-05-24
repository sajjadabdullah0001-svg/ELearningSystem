package com.smartlearn.service.impl;

import com.smartlearn.model.Course;
import com.smartlearn.model.LearningMaterial;
import com.smartlearn.model.StudentCertificate;
import com.smartlearn.service.StudentService;
import com.smartlearn.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StudentServiceImpl implements StudentService {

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
    public List<Course> getEnrolledCourses(int studentId) {
        List<Course> list = new ArrayList<>();
        String sql = """
                SELECT c.id, c.title, c.description, c.teacher_id, c.category, c.level
                FROM enrollments e
                JOIN courses c ON c.id = e.course_id
                WHERE e.student_id = ?
                ORDER BY c.id
                """;
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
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
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load enrolled courses", ex);
        }
        return list;
    }

    @Override
    public void enroll(int studentId, int courseId) {
        String sql = "INSERT OR IGNORE INTO enrollments(student_id, course_id, progress_percent) VALUES (?, ?, 0)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Enrollment failed", ex);
        }
    }

    @Override
    public void dropEnrollment(int studentId, int courseId) {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot drop course enrollment", ex);
        }
    }

    @Override
    public List<String> getEnrollmentsWithProgress(int studentId) {
        List<String> lines = new ArrayList<>();
        String sql = """
                SELECT c.id, c.title, e.progress_percent
                FROM enrollments e
                JOIN courses c ON c.id = e.course_id
                WHERE e.student_id = ?
                ORDER BY c.id
                """;
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add("Course #" + rs.getInt("id") + " - " + rs.getString("title") + " | Progress: " + rs.getDouble("progress_percent") + "%");
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load enrollments", ex);
        }
        return lines;
    }

    @Override
    public String generateCertificate(int studentId, int courseId) {
        String code = "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String sql = "INSERT INTO certificates(student_id, course_id, issue_date, certificate_code) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, LocalDate.now().toString());
            ps.setString(4, code);
            ps.executeUpdate();
            return code;
        } catch (Exception ex) {
            throw new RuntimeException("Certificate generation failed", ex);
        }
    }

    @Override
    public List<StudentCertificate> getCertificateHistory(int studentId) {
        List<StudentCertificate> certificates = new ArrayList<>();
        String sql = """
                SELECT cert.id, c.title, cert.issue_date, cert.certificate_code
                FROM certificates cert
                JOIN courses c ON c.id = cert.course_id
                WHERE cert.student_id = ?
                ORDER BY cert.id DESC
                """;
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    certificates.add(new StudentCertificate(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("issue_date"),
                            rs.getString("certificate_code")
                    ));
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load certificate history", ex);
        }
        return certificates;
    }

    @Override
    public void deleteCertificate(int studentId, int certificateId) {
        String sql = "DELETE FROM certificates WHERE id = ? AND student_id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, certificateId);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot delete certificate", ex);
        }
    }

    @Override
    public List<LearningMaterial> getLearningMaterials(int studentId) {
        List<LearningMaterial> materials = new ArrayList<>();
        String sql = """
                SELECT l.id, c.title, l.title AS topic_name, l.pdf_path, l.video_link, l.duration
                FROM lessons l
                JOIN courses c ON c.id = l.course_id
                JOIN enrollments e ON e.course_id = c.id
                WHERE e.student_id = ?
                ORDER BY l.id DESC
                """;
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materials.add(new LearningMaterial(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("topic_name"),
                            rs.getString("pdf_path"),
                            rs.getString("video_link"),
                            rs.getInt("duration")
                    ));
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("Cannot load learning materials", ex);
        }
        return materials;
    }
}
