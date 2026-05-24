package com.smartlearn.service.impl;

import com.smartlearn.dao.CourseRepository;
import com.smartlearn.dao.impl.CourseRepositoryImpl;
import com.smartlearn.model.Course;
import com.smartlearn.service.CourseService;
import java.util.List;

public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository = new CourseRepositoryImpl();

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
}
