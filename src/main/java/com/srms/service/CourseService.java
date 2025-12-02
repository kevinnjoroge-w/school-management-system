package com.srms.service;

import com.srms.model.Course;
import com.srms.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    /**
     * Save or update a course
     */
    public Course saveCourse(Course course) {
        validateCourse(course);
        return courseRepository.save(course);
    }
    
    /**
     * Get course by ID
     */
    public Optional<Course> getCourseById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }
        return courseRepository.findById(id);
    }
    
    /**
     * Get all courses
     */
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
    
    /**
     * Get course by course code
     */
    public Optional<Course> getCourseByCourseCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty");
        }
        return courseRepository.findByCourseCode(courseCode);
    }
    
    /**
     * Search courses by name
     */
    public List<Course> searchCoursesByName(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        return courseRepository.findByCourseNameContainingIgnoreCase(courseName);
    }
    
    /**
     * Delete a course by ID
     */
    public void deleteCourse(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }
        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("Course with ID " + id + " not found");
        }
        courseRepository.deleteById(id);
    }
    
    /**
     * Update a course
     */
    public Course updateCourse(Course course) {
        if (course == null || course.getId() == null) {
            throw new IllegalArgumentException("Invalid course data");
        }
        if (!courseRepository.existsById(course.getId())) {
            throw new IllegalArgumentException("Course with ID " + course.getId() + " not found");
        }
        validateCourse(course);
        return courseRepository.save(course);
    }
    
    /**
     * Validate course data
     */
    private void validateCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        
        if (course.getCourseCode() == null || course.getCourseCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Course code is required");
        }
        
        if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
            throw new IllegalArgumentException("Course name is required");
        }
        
        if (course.getCredits() == null || course.getCredits() < 1 || course.getCredits() > 6) {
            throw new IllegalArgumentException("Credits must be between 1 and 6");
        }
    }
}
