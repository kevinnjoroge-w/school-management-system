package com.srms.service;

import com.srms.model.Student;
import com.srms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    /**
     * Save or update a student
     */
    public Student saveStudent(Student student) {
        validateStudent(student);
        return studentRepository.save(student);
    }
    
    /**
     * Get student by ID
     */
    public Optional<Student> getStudentById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }
        return studentRepository.findById(id);
    }
    
    /**
     * Get all students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    /**
     * Get student by registration number
     */
    public Optional<Student> getStudentByRegistrationNumber(String regNo) {
        if (regNo == null || regNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration number cannot be empty");
        }
        return studentRepository.findByRegistrationNumber(regNo);
    }
    
    /**
     * Get student by email
     */
    public Optional<Student> getStudentByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        return studentRepository.findByEmail(email);
    }
    
    /**
     * Get all students in a department
     */
    public List<Student> getStudentsByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty");
        }
        return studentRepository.findByDepartment(department);
    }
    
    /**
     * Search students by last name
     */
    public List<Student> searchStudentsByLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        return studentRepository.findByLastNameContainingIgnoreCase(lastName);
    }
    
    /**
     * Delete a student by ID
     */
    public void deleteStudent(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Student with ID " + id + " not found");
        }
        studentRepository.deleteById(id);
    }
    
    /**
     * Update a student
     */
    public Student updateStudent(Student student) {
        if (student == null || student.getId() == null) {
            throw new IllegalArgumentException("Invalid student data");
        }
        if (!studentRepository.existsById(student.getId())) {
            throw new IllegalArgumentException("Student with ID " + student.getId() + " not found");
        }
        validateStudent(student);
        return studentRepository.save(student);
    }
    
    /**
     * Validate student data
     */
    private void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        if (student.getRegistrationNumber() == null || student.getRegistrationNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Registration number is required");
        }
        
        if (student.getFirstName() == null || student.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        
        if (student.getLastName() == null || student.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        
        if (student.getEnrollmentDate() == null) {
            throw new IllegalArgumentException("Enrollment date is required");
        }
        
        // Validate email format if provided
        if (student.getEmail() != null && !student.getEmail().isEmpty()) {
            if (!isValidEmail(student.getEmail())) {
                throw new IllegalArgumentException("Invalid email format");
            }
        }
    }
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}
