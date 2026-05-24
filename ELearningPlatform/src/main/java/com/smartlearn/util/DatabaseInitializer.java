package com.smartlearn.util;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection connection = DatabaseManager.getConnection(); Statement st = connection.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL,
                        created_at TEXT DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS courses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        description TEXT,
                        teacher_id INTEGER,
                        category TEXT,
                        level TEXT,
                        FOREIGN KEY(teacher_id) REFERENCES users(id)
                    )
                    """);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS enrollments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id INTEGER NOT NULL,
                        course_id INTEGER NOT NULL,
                        enrolled_at TEXT DEFAULT CURRENT_TIMESTAMP,
                        progress_percent REAL DEFAULT 0,
                        UNIQUE(student_id, course_id)
                    )
                    """);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS lessons (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        course_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        content_type TEXT NOT NULL,
                        content_path TEXT,
                        pdf_path TEXT,
                        video_link TEXT,
                        duration INTEGER DEFAULT 0
                    )
                    """);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS certificates (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id INTEGER NOT NULL,
                        course_id INTEGER NOT NULL,
                        issue_date TEXT DEFAULT CURRENT_TIMESTAMP,
                        certificate_code TEXT UNIQUE
                    )
                    """);

            seedUsers(st);
            seedCourses(st);
            ensureLessonColumns(st);
        } catch (Exception ex) {
            throw new RuntimeException("Database setup failed", ex);
        }
    }

    private static void seedUsers(Statement st) throws Exception {
        String hash = BCrypt.withDefaults().hashToString(12, "123456".toCharArray());
        st.executeUpdate("INSERT OR IGNORE INTO users (id, name, email, password_hash, role) VALUES (1, 'Admin User', 'admin@gmail.com', '" + hash + "', 'ADMIN')");
        st.executeUpdate("INSERT OR IGNORE INTO users (id, name, email, password_hash, role) VALUES (2, 'Teacher User', 'teacher@gmail.com', '" + hash + "', 'TEACHER')");
        st.executeUpdate("INSERT OR IGNORE INTO users (id, name, email, password_hash, role) VALUES (3, 'Student User', 'student@gmail.com', '" + hash + "', 'STUDENT')");
    }

    private static void seedCourses(Statement st) throws Exception {
        st.executeUpdate("INSERT OR IGNORE INTO courses (id, title, description, teacher_id, category, level) VALUES (1, 'Java Fundamentals', 'Start OOP with Java basics', 2, 'Programming', 'Beginner')");
        st.executeUpdate("INSERT OR IGNORE INTO courses (id, title, description, teacher_id, category, level) VALUES (2, 'Advanced Java OOP', 'Inheritance, polymorphism and design', 2, 'Programming', 'Intermediate')");
    }

    private static void ensureLessonColumns(Statement st) throws Exception {
        boolean hasPdfPath = false;
        boolean hasVideoLink = false;
        try (ResultSet rs = st.executeQuery("PRAGMA table_info(lessons)")) {
            while (rs.next()) {
                String column = rs.getString("name");
                if ("pdf_path".equalsIgnoreCase(column)) {
                    hasPdfPath = true;
                } else if ("video_link".equalsIgnoreCase(column)) {
                    hasVideoLink = true;
                }
            }
        }
        if (!hasPdfPath) {
            st.execute("ALTER TABLE lessons ADD COLUMN pdf_path TEXT");
        }
        if (!hasVideoLink) {
            st.execute("ALTER TABLE lessons ADD COLUMN video_link TEXT");
        }
    }
}
