package com.srms.service;

import com.srms.model.Enrollment;
import com.srms.model.Student;
import com.srms.model.Course;
import com.srms.repository.EnrollmentRepository;
import com.srms.repository.StudentRepository;
import com.srms.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Enrollment enrollStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));

        if (enrollmentRepository.findByStudentAndCourse(student, course).isPresent()) {
            throw new IllegalArgumentException("Student already enrolled in course");
        }

        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment saveEnrollment(Enrollment enrollment) {
        validateEnrollment(enrollment);
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment getEnrollmentById(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid enrollment ID");
        return enrollmentRepository.findById(id).orElse(null);
    }

    public List<Enrollment> getAllEnrollments() { return enrollmentRepository.findAll(); }

    public List<Enrollment> getEnrollmentsByStudent(Student student) {
        if (student == null) throw new IllegalArgumentException("Student required");
        return enrollmentRepository.findByStudent(student);
    }

    public List<Enrollment> getEnrollmentsByCourse(Course course) {
        if (course == null) throw new IllegalArgumentException("Course required");
        return enrollmentRepository.findByCourse(course);
    }

    public List<Student> getStudentsInCourse(Long courseId) {
        if (courseId == null || courseId <= 0) throw new IllegalArgumentException("Invalid course ID");
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }

    public List<Course> getCoursesByStudent(Long studentId) {
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Invalid student ID");
        return enrollmentRepository.findCoursesByStudentId(studentId);
    }

    public Enrollment updateGrade(Long enrollmentId, BigDecimal grade) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId).orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        validateGrade(grade);
        enrollment.setGrade(grade);
        enrollment.setGradeLetterGrade(enrollment.convertToLetterGrade(grade));
        return enrollmentRepository.save(enrollment);
    }

    public void deleteEnrollment(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid enrollment ID");
        if (!enrollmentRepository.existsById(id)) throw new IllegalArgumentException("Enrollment not found: " + id);
        enrollmentRepository.deleteById(id);
    }

    public void removeStudentFromCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course).orElseThrow(() -> new IllegalArgumentException("Not enrolled"));
        enrollmentRepository.delete(enrollment);
    }

    public List<Enrollment> getStudentTranscript(Long studentId) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        return enrollmentRepository.findByStudent(student);
    }

    public List<Student> getCourseRoster(Long courseId) {
        courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }

    private void validateEnrollment(Enrollment enrollment) {
        if (enrollment == null) throw new IllegalArgumentException("Enrollment cannot be null");
        if (enrollment.getStudent() == null) throw new IllegalArgumentException("Student required");
        if (enrollment.getCourse() == null) throw new IllegalArgumentException("Course required");
        if (enrollment.getEnrollmentDate() == null) throw new IllegalArgumentException("Enrollment date required");
    }

    private void validateGrade(BigDecimal grade) {
        if (grade != null) {
            if (grade.compareTo(BigDecimal.ZERO) < 0 || grade.compareTo(new BigDecimal("100")) > 0) throw new IllegalArgumentException("Grade must be 0-100");
        }
    }
}
