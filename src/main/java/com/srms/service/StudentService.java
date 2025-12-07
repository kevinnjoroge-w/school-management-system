package com.srms.service;

import com.srms.model.Student;
import com.srms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student saveStudent(Student student) {
        validate(student);
        return studentRepository.save(student);
    }

    public Optional<Student> getStudentById(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid student ID");
        return studentRepository.findById(id);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentByRegistrationNumber(String regNo) {
        if (regNo == null || regNo.isBlank()) throw new IllegalArgumentException("Registration number required");
        return studentRepository.findByRegistrationNumber(regNo);
    }

    public Optional<Student> getStudentByEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email required");
        return studentRepository.findByEmail(email);
    }

    public List<Student> getStudentsByDepartment(String department) {
        if (department == null || department.isBlank()) throw new IllegalArgumentException("Department required");
        return studentRepository.findByDepartment(department);
    }

    public List<Student> searchStudentsByLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("Last name required");
        return studentRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    public void deleteStudent(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid student ID");
        if (!studentRepository.existsById(id)) throw new IllegalArgumentException("Student not found: " + id);
        studentRepository.deleteById(id);
    }

    public Student updateStudent(Student student) {
        if (student == null || student.getId() == null) throw new IllegalArgumentException("Invalid student data");
        if (!studentRepository.existsById(student.getId())) throw new IllegalArgumentException("Student not found: " + student.getId());
        validate(student);
        return studentRepository.save(student);
    }

    private void validate(Student s) {
        if (s == null) throw new IllegalArgumentException("Student cannot be null");
        if (s.getRegistrationNumber() == null || s.getRegistrationNumber().isBlank()) throw new IllegalArgumentException("Registration number required");
        if (s.getFirstName() == null || s.getFirstName().isBlank()) throw new IllegalArgumentException("First name required");
        if (s.getLastName() == null || s.getLastName().isBlank()) throw new IllegalArgumentException("Last name required");
        if (s.getEnrollmentDate() == null) throw new IllegalArgumentException("Enrollment date required");
        if (s.getEmail() != null && !s.getEmail().isBlank() && !s.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$"))
            throw new IllegalArgumentException("Invalid email");
    }
}
