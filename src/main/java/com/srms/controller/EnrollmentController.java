package com.srms.controller;

import com.srms.model.Enrollment;
import com.srms.model.Student;
import com.srms.model.Course;
import com.srms.service.EnrollmentService;
import com.srms.service.StudentService;
import com.srms.service.CourseService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ResourceBundle;

@Component
public class EnrollmentController implements Initializable {
    
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentController(EnrollmentService enrollmentService, StudentService studentService, CourseService courseService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.courseService = courseService;
    }
    
    @FXML
    private TableView<Enrollment> enrollmentTable;
    
    @FXML
    private TableColumn<Enrollment, Long> idColumn;
    
    @FXML
    private TableColumn<Enrollment, String> studentColumn;
    
    @FXML
    private TableColumn<Enrollment, String> courseColumn;
    
    @FXML
    private TableColumn<Enrollment, LocalDate> enrollmentDateColumn;
    
    @FXML
    private TableColumn<Enrollment, BigDecimal> gradeColumn;
    
    @FXML
    private ComboBox<Student> studentCombo;
    
    @FXML
    private ComboBox<Course> courseCombo;
    
    @FXML
    private DatePicker enrollmentDatePicker;
    
    @FXML
    private Spinner<Integer> gradeSpinner;
    
    @FXML
    private Button enrollButton;
    
    @FXML
    private Button updateGradeButton;
    
    @FXML
    private Button removeButton;
    
    @FXML
    private Button clearButton;
    
    @FXML
    private Label statusLabel;
    
    private Enrollment selectedEnrollment = null;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupSpinners();
        setupComboBoxes();
        setupTableColumns();
        loadEnrollments();
        setupTableSelectionListener();
    }
    
    /**
     * Setup spinner for grade
     */
    private void setupSpinners() {
        gradeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0));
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
     * Setup table columns binding
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        
        studentColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStudent().getFullName()));
        
        courseColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCourse().getCourseCode()));
        
        enrollmentDateColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getEnrollmentDate()));
        
        gradeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getGrade()));
    }
    
    /**
     * Load all enrollments from database
     */
    private void loadEnrollments() {
        try {
            enrollmentTable.setItems(FXCollections.observableArrayList(enrollmentService.getAllEnrollments()));
            updateStatus("Enrollments loaded successfully", "success");
        } catch (Exception e) {
            updateStatus("Error loading enrollments: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Setup table selection listener
     */
    private void setupTableSelectionListener() {
        enrollmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedEnrollment = newVal;
                populateFields(newVal);
            }
        });
    }
    
    /**
     * Populate fields with selected enrollment data
     */
    private void populateFields(Enrollment enrollment) {
        studentCombo.setValue(enrollment.getStudent());
        courseCombo.setValue(enrollment.getCourse());
        enrollmentDatePicker.setValue(enrollment.getEnrollmentDate());
        gradeSpinner.getValueFactory().setValue(enrollment.getGrade() != null ? enrollment.getGrade().intValue() : 0);
    }
    
    /**
     * Handle Enroll Student button
     */
    @FXML
    private void handleEnrollStudent() {
        try {
            if (!validateEnrollmentInput()) return;
            
            Student student = studentCombo.getValue();
            Course course = courseCombo.getValue();
            
            enrollmentService.enrollStudent(student.getId(), course.getId());
            loadEnrollments();
            clearFields();
            updateStatus("Student enrolled successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error enrolling student: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Update Grade button
     */
    @FXML
    private void handleUpdateGrade() {
        try {
            if (selectedEnrollment == null) {
                updateStatus("Please select an enrollment to update", "warning");
                return;
            }
            
            BigDecimal grade = new BigDecimal(gradeSpinner.getValue());
            enrollmentService.updateGrade(selectedEnrollment.getId(), grade);
            
            loadEnrollments();
            clearFields();
            updateStatus("Grade updated successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error updating grade: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Remove Student from Course button
     */
    @FXML
    private void handleRemoveEnrollment() {
        try {
            if (selectedEnrollment == null) {
                updateStatus("Please select an enrollment to remove", "warning");
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Removal");
            alert.setHeaderText("Remove Student from Course");
            alert.setContentText("Are you sure you want to remove " + selectedEnrollment.getStudent().getFullName() + 
                                 " from " + selectedEnrollment.getCourse().getCourseName() + "?");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                enrollmentService.removeStudentFromCourse(
                    selectedEnrollment.getStudent().getId(),
                    selectedEnrollment.getCourse().getId()
                );
                loadEnrollments();
                clearFields();
                selectedEnrollment = null;
                updateStatus("Student removed from course successfully", "success");
            }
        } catch (Exception e) {
            updateStatus("Error removing enrollment: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Clear Fields button
     */
    @FXML
    private void handleClearFields() {
        clearFields();
        selectedEnrollment = null;
        enrollmentTable.getSelectionModel().clearSelection();
        updateStatus("Fields cleared", "info");
    }
    
    /**
     * Clear all input fields
     */
    private void clearFields() {
        studentCombo.setValue(null);
        courseCombo.setValue(null);
        enrollmentDatePicker.setValue(null);
        gradeSpinner.getValueFactory().setValue(0);
    }
    
    /**
     * Validate enrollment input
     */
    private boolean validateEnrollmentInput() {
        if (studentCombo.getValue() == null) {
            updateStatus("Please select a student", "error");
            return false;
        }
        if (courseCombo.getValue() == null) {
            updateStatus("Please select a course", "error");
            return false;
        }
        return true;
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
