package com.smartlearn.model;

public class LearningMaterial {
    private final int id;
    private final String courseTitle;
    private final String topicName;
    private final String pdfPath;
    private final String videoLink;
    private final int durationMinutes;

    public LearningMaterial(int id, String courseTitle, String topicName, String pdfPath, String videoLink, int durationMinutes) {
        this.id = id;
        this.courseTitle = courseTitle;
        this.topicName = topicName;
        this.pdfPath = pdfPath;
        this.videoLink = videoLink;
        this.durationMinutes = durationMinutes;
    }

    public int getId() {
        return id;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getTopicName() {
        return topicName;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}
