package com.smartlearn.model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private int id;
    private String title;
    private String description;
    private int teacherId;
    private String category;
    private String level;
    private final List<Lesson> lessons = new ArrayList<>();

    public Course(int id, String title, String description, int teacherId, String category, String level) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.teacherId = teacherId;
        this.category = category;
        this.level = level;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getCategory() {
        return category;
    }

    public String getLevel() {
        return level;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public void addLesson(Lesson lesson) {
        lessons.add(lesson);
    }
}
