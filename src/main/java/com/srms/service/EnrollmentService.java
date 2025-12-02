package com.srms.service;

import com.srms.model.Enrollment;
import com.srms.model.Student;
import com.srms.model.Course;
import com.srms.repository.EnrollmentRepository;
import com.srms.repository.StudentRepository;
import com.srms.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EnrollmentService {
    
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    /**
     * Enroll a student in a course
     */
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        
        // Check if student is already enrolled
        Optional<Enrollment> existing = enrollmentRepository.findByStudentAndCourse(student, course);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Student is already enrolled in this course");
        }
        
        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        return enrollmentRepository.save(enrollment);
    }
    
    /**
     * Save or update an enrollment
     */
    public Enrollment saveEnrollment(Enrollment enrollment) {
        validateEnrollment(enrollment);
        return enrollmentRepository.save(enrollment);
    }
    
    /**
     * Get enrollment by ID
     */
    public Optional<Enrollment> getEnrollmentById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID");
        }
        return enrollmentRepository.findById(id);
    }
    
    /**
     * Get all enrollments
     */
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
    
    /**
     * Get all enrollments for a student
     */
    public List<Enrollment> getEnrollmentsByStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        return enrollmentRepository.findByStudent(student);
    }
    
    /**
     * Get all enrollments for a course
     */
    public List<Enrollment> getEnrollmentsByCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        return enrollmentRepository.findByCourse(course);
    }
    
    /**
     * Get all students enrolled in a course
     */
    public List<Student> getStudentsInCourse(Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }
    
    /**
     * Get all courses taken by a student
     */
    public List<Course> getCoursesByStudent(Long studentId) {
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }
        return enrollmentRepository.findCoursesByStudentId(studentId);
    }
    
    /**
     * Update student grade
     */
    public Enrollment updateGrade(Long enrollmentId, BigDecimal grade) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        
        validateGrade(grade);
        enrollment.setGrade(grade);
        enrollment.setGradeLetterGrade(enrollment.convertToLetterGrade(grade));
        
        return enrollmentRepository.save(enrollment);
    }
    
    /**
     * Delete an enrollment
     */
    public void deleteEnrollment(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID");
        }
        if (!enrollmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Enrollment with ID " + id + " not found");
        }
        enrollmentRepository.deleteById(id);
    }
    
    /**
     * Remove student from a course
     */
    public void removeStudentFromCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        
        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
            .orElseThrow(() -> new IllegalArgumentException("Student is not enrolled in this course"));
        
        enrollmentRepository.delete(enrollment);
    }
    
    /**
     * Get student transcript (all grades)
     */
    public List<Enrollment> getStudentTranscript(Long studentId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        return enrollmentRepository.findByStudent(student);
    }
    
    /**
     * Get course roster (all enrolled students)
     */
    public List<Student> getCourseRoster(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }
    
    /**
     * Validate enrollment data
     */
    private void validateEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        
        if (enrollment.getStudent() == null) {
            throw new IllegalArgumentException("Student is required");
        }
        
        if (enrollment.getCourse() == null) {
            throw new IllegalArgumentException("Course is required");
        }
        
        if (enrollment.getEnrollmentDate() == null) {
            throw new IllegalArgumentException("Enrollment date is required");
        }
    }
    
    /**
     * Validate grade
     */
    private void validateGrade(BigDecimal grade) {
        if (grade != null) {
            if (grade.compareTo(BigDecimal.ZERO) < 0 || grade.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Grade must be between 0 and 100");
            }
        }
    }
}
