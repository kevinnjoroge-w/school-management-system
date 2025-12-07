package com.srms.controller;

import com.srms.model.Course;
import com.srms.model.Student;
import com.srms.model.Enrollment;
import com.srms.service.StudentService;
import com.srms.service.CourseService;
import com.srms.service.EnrollmentService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

@Component
public class ReportsController implements Initializable {
    
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public ReportsController(StudentService studentService, CourseService courseService, EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }
    
    @FXML
    private ComboBox<Student> studentCombo;
    
    @FXML
    private ComboBox<Course> courseCombo;
    
    @FXML
    private TextArea reportArea;
    
    @FXML
    private Button studentTranscriptButton;
    
    @FXML
    private Button courseRosterButton;
    
    @FXML
    private Button exportCSVButton;
    
    @FXML
    private Label statusLabel;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupComboBoxes();
    }
    
    /**
     * Setup combo boxes with students and courses
     */
    private void setupComboBoxes() {
        // Load students
        studentCombo.setItems(FXCollections.observableArrayList(studentService.getAllStudents()));
        studentCombo.setCellFactory(lv -> new ListCell<Student>() {
            @Override
            protected void updateItem(Student item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getFullName() + " (" + item.getRegistrationNumber() + ")");
            }
        });
        studentCombo.setButtonCell(new ListCell<Student>() {
            @Override
            protected void updateItem(Student item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getFullName() + " (" + item.getRegistrationNumber() + ")");
            }
        });
        
        // Load courses
        courseCombo.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
        courseCombo.setCellFactory(lv -> new ListCell<Course>() {
            @Override
            protected void updateItem(Course item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getCourseCode() + " - " + item.getCourseName());
            }
        });
        courseCombo.setButtonCell(new ListCell<Course>() {
            @Override
            protected void updateItem(Course item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getCourseCode() + " - " + item.getCourseName());
            }
        });
    }
    
    /**
     * Handle Student Transcript Report
     */
    @FXML
    private void handleStudentTranscript() {
        try {
            if (studentCombo.getValue() == null) {
                updateStatus("Please select a student", "warning");
                return;
            }
            
            Student student = studentCombo.getValue();
            List<Enrollment> enrollments = enrollmentService.getStudentTranscript(student.getId());
            
            StringBuilder report = new StringBuilder();
            report.append("========================================\n");
            report.append("STUDENT TRANSCRIPT\n");
            report.append("========================================\n\n");
            
            report.append("Student Name: ").append(student.getFullName()).append("\n");
            report.append("Registration Number: ").append(student.getRegistrationNumber()).append("\n");
            report.append("Email: ").append(student.getEmail() != null ? student.getEmail() : "N/A").append("\n");
            report.append("Department: ").append(student.getDepartment() != null ? student.getDepartment() : "N/A").append("\n");
            report.append("Enrollment Date: ").append(student.getEnrollmentDate()).append("\n");
            
            report.append("\n----------------------------------------\n");
            report.append("COURSES AND GRADES\n");
            report.append("----------------------------------------\n\n");
            
            if (enrollments.isEmpty()) {
                report.append("No courses enrolled.\n");
            } else {
                report.append(String.format("%-15s %-30s %-10s %-10s\n", "Code", "Course Name", "Credits", "Grade"));
                report.append("-".repeat(70)).append("\n");
                
                double totalPoints = 0;
                int totalCredits = 0;
                
                for (Enrollment enrollment : enrollments) {
                    Course course = enrollment.getCourse();
                    String grade = enrollment.getGrade() != null ? enrollment.getGrade().toString() : "N/A";
                    report.append(String.format("%-15s %-30s %-10s %-10s\n", 
                        course.getCourseCode(), 
                        course.getCourseName(), 
                        course.getCredits(), 
                        grade));
                    
                    if (enrollment.getGrade() != null) {
                        totalPoints += enrollment.getGrade().doubleValue() * course.getCredits();
                        totalCredits += course.getCredits();
                    }
                }
                
                report.append("-".repeat(70)).append("\n");
                if (totalCredits > 0) {
                    double gpa = totalPoints / totalCredits;
                    report.append(String.format("GPA: %.2f\n", gpa));
                }
            }
            
            report.append("\n========================================\n");
            report.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
            
            reportArea.setText(report.toString());
            updateStatus("Transcript generated successfully", "success");
        } catch (Exception e) {
            updateStatus("Error generating transcript: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Course Roster Report
     */
    @FXML
    private void handleCourseRoster() {
        try {
            if (courseCombo.getValue() == null) {
                updateStatus("Please select a course", "warning");
                return;
            }
            
            Course course = courseCombo.getValue();
            List<Student> students = enrollmentService.getCourseRoster(course.getId());
            
            StringBuilder report = new StringBuilder();
            report.append("========================================\n");
            report.append("COURSE ROSTER\n");
            report.append("========================================\n\n");
            
            report.append("Course Code: ").append(course.getCourseCode()).append("\n");
            report.append("Course Name: ").append(course.getCourseName()).append("\n");
            report.append("Credits: ").append(course.getCredits()).append("\n");
            report.append("Instructor: ").append(course.getInstructor() != null ? course.getInstructor() : "N/A").append("\n");
            report.append("Capacity: ").append(course.getCapacity()).append("\n");
            
            report.append("\n----------------------------------------\n");
            report.append("ENROLLED STUDENTS\n");
            report.append("----------------------------------------\n\n");
            
            if (students.isEmpty()) {
                report.append("No students enrolled in this course.\n");
            } else {
                report.append(String.format("%-20s %-30s %-15s\n", "Reg Number", "Student Name", "Department"));
                report.append("-".repeat(70)).append("\n");
                
                for (Student student : students) {
                    report.append(String.format("%-20s %-30s %-15s\n", 
                        student.getRegistrationNumber(), 
                        student.getFullName(),
                        student.getDepartment() != null ? student.getDepartment() : "N/A"));
                }
                
                report.append("-".repeat(70)).append("\n");
                report.append("Total Enrolled: ").append(students.size()).append(" / ").append(course.getCapacity()).append("\n");
            }
            
            report.append("\n========================================\n");
            report.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
            
            reportArea.setText(report.toString());
            updateStatus("Roster generated successfully", "success");
        } catch (Exception e) {
            updateStatus("Error generating roster: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Export to CSV
     */
    @FXML
    private void handleExportCSV() {
        try {
            if (reportArea.getText().isEmpty()) {
                updateStatus("Please generate a report first", "warning");
                return;
            }
            
            String filename = "report_" + System.currentTimeMillis() + ".csv";
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(reportArea.getText());
            }
            
            updateStatus("Report exported to " + filename, "success");
        } catch (IOException e) {
            updateStatus("Error exporting report: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Update status label with message
     */
    private void updateStatus(String message, String type) {
        statusLabel.setText(message);
        statusLabel.setStyle(switch (type) {
            case "success" -> "-fx-text-fill: green;";
            case "error" -> "-fx-text-fill: red;";
            case "warning" -> "-fx-text-fill: orange;";
            default -> "-fx-text-fill: blue;";
        });
    }
}
