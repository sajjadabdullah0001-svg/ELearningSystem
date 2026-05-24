package com.smartlearn.model;

public class Certificate {
    private int id;
    private int studentId;
    private int courseId;
    private String issueDate;
    private String certificateCode;

    public Certificate(int id, int studentId, int courseId, String issueDate, String certificateCode) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.issueDate = issueDate;
        this.certificateCode = certificateCode;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
    public String getIssueDate() { return issueDate; }
    public String getCertificateCode() { return certificateCode; }
}
