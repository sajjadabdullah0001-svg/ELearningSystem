package com.smartlearn.model;

public class StudentCertificate {
    private final int id;
    private final String courseTitle;
    private final String issueDate;
    private final String certificateCode;

    public StudentCertificate(int id, String courseTitle, String issueDate, String certificateCode) {
        this.id = id;
        this.courseTitle = courseTitle;
        this.issueDate = issueDate;
        this.certificateCode = certificateCode;
    }

    public int getId() {
        return id;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public String getCertificateCode() {
        return certificateCode;
    }
}
