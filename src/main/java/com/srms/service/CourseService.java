package com.srms.service;

import com.srms.model.Course;
import com.srms.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course saveCourse(Course course) {
        validate(course);
        return courseRepository.save(course);
    }

    public Optional<Course> getCourseById(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid course ID");
        return courseRepository.findById(id);
    }

    public List<Course> getAllCourses() { return courseRepository.findAll(); }

    public Optional<Course> getCourseByCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) throw new IllegalArgumentException("Course code required");
        return courseRepository.findByCourseCode(courseCode);
    }

    public List<Course> searchCoursesByName(String courseName) {
        if (courseName == null || courseName.isBlank()) throw new IllegalArgumentException("Course name required");
        return courseRepository.findByCourseNameContainingIgnoreCase(courseName);
    }

    public void deleteCourse(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid course ID");
        if (!courseRepository.existsById(id)) throw new IllegalArgumentException("Course not found: " + id);
        courseRepository.deleteById(id);
    }

    public Course updateCourse(Course course) {
        if (course == null || course.getId() == null) throw new IllegalArgumentException("Invalid course data");
        if (!courseRepository.existsById(course.getId())) throw new IllegalArgumentException("Course not found: " + course.getId());
        validate(course);
        return courseRepository.save(course);
    }

    private void validate(Course c) {
        if (c == null) throw new IllegalArgumentException("Course cannot be null");
        if (c.getCourseCode() == null || c.getCourseCode().isBlank()) throw new IllegalArgumentException("Course code required");
        if (c.getCourseName() == null || c.getCourseName().isBlank()) throw new IllegalArgumentException("Course name required");
        if (c.getCredits() == null || c.getCredits() < 1 || c.getCredits() > 6) throw new IllegalArgumentException("Credits must be 1-6");
    }
}
