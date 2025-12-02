package com.srms.model;

import jakarta.persistence.*;
import java.util.Objects;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "course_id"})
})
public class Enrollment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    @Column(nullable = false)
    private LocalDate enrollmentDate;
    
    @Column
    private BigDecimal grade;
    
    @Column
    private String gradeLetterGrade;
    
    public Enrollment() {
    }

    public Enrollment(Long id, Student student, Course course, LocalDate enrollmentDate,
                      BigDecimal grade, String gradeLetterGrade) {
        this.id = id;
        this.student = student;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
        this.grade = grade;
        this.gradeLetterGrade = gradeLetterGrade;
    }

    public Enrollment(Student student, Course course, LocalDate enrollmentDate) {
        this.student = student;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public BigDecimal getGrade() { return grade; }
    public void setGrade(BigDecimal grade) { this.grade = grade; }

    public String getGradeLetterGrade() { return gradeLetterGrade; }
    public void setGradeLetterGrade(String gradeLetterGrade) { this.gradeLetterGrade = gradeLetterGrade; }

    public String convertToLetterGrade(BigDecimal score) {
        if (score == null) return null;
        double numericGrade = score.doubleValue();
        if (numericGrade >= 80) return "A";
        if (numericGrade >= 70) return "B";
        if (numericGrade >= 60) return "C";
        if (numericGrade >= 50) return "D";
        return "F";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Enrollment that = (Enrollment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
