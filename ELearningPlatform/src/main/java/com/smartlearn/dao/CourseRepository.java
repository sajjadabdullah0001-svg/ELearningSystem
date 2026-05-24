package com.smartlearn.dao;

import com.smartlearn.model.Course;
import java.util.List;

public interface CourseRepository {
    List<Course> findAll();
}
