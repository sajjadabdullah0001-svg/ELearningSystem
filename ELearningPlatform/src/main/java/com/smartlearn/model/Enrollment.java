package com.smartlearn.model;

public class Enrollment {
    private int id;
    private int studentId;
    private int courseId;
    private double progressPercent;

    public Enrollment(int id, int studentId, int courseId, double progressPercent) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.progressPercent = progressPercent;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
    public double getProgressPercent() { return progressPercent; }
}
