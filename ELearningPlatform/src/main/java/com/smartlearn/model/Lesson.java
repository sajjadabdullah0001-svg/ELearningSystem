package com.smartlearn.model;

import com.smartlearn.model.enums.ContentType;

public class Lesson {
    private int id;
    private int courseId;
    private String title;
    private ContentType contentType;
    private String contentPath;
    private int durationMinutes;

    public Lesson(int id, int courseId, String title, ContentType contentType, String contentPath, int durationMinutes) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.contentType = contentType;
        this.contentPath = contentPath;
        this.durationMinutes = durationMinutes;
    }

    public int getId() { return id; }
    public int getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public ContentType getContentType() { return contentType; }
    public String getContentPath() { return contentPath; }
    public int getDurationMinutes() { return durationMinutes; }
}
