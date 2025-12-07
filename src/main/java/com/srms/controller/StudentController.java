package com.srms.controller;

import com.srms.model.Student;
import com.srms.service.StudentService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

@Component
public class StudentController implements Initializable {
    
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
    
    @FXML
    private TableView<Student> studentTable;
    
    @FXML
    private TableColumn<Student, Long> idColumn;
    
    @FXML
    private TableColumn<Student, String> regNoColumn;
    
    @FXML
    private TableColumn<Student, String> firstNameColumn;
    
    @FXML
    private TableColumn<Student, String> lastNameColumn;
    
    @FXML
    private TableColumn<Student, String> emailColumn;
    
    @FXML
    private TableColumn<Student, String> departmentColumn;
    
    @FXML
    private TextField regNoField;
    
    @FXML
    private TextField firstNameField;
    
    @FXML
    private TextField lastNameField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private TextField departmentField;
    
    @FXML
    private DatePicker dobDatePicker;
    
    @FXML
    private Button addButton;
    
    @FXML
    private Button updateButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button clearButton;
    
    @FXML
    private Label statusLabel;
    
    private Student selectedStudent = null;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();
        loadStudents();
        setupTableSelectionListener();
    }
    
    /**
     * Setup table columns binding
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        
        regNoColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRegistrationNumber()));
        
        firstNameColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFirstName()));
        
        lastNameColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getLastName()));
        
        emailColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail() != null ? cellData.getValue().getEmail() : ""));
        
        departmentColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDepartment() != null ? cellData.getValue().getDepartment() : ""));
    }
    
    /**
     * Load all students from database
     */
    private void loadStudents() {
        try {
            studentTable.setItems(FXCollections.observableArrayList(studentService.getAllStudents()));
            updateStatus("Students loaded successfully", "success");
        } catch (Exception e) {
            updateStatus("Error loading students: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Setup table selection listener
     */
    private void setupTableSelectionListener() {
        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedStudent = newVal;
                populateFields(newVal);
            }
        });
    }
    
    /**
     * Populate fields with selected student data
     */
    private void populateFields(Student student) {
        regNoField.setText(student.getRegistrationNumber());
        firstNameField.setText(student.getFirstName());
        lastNameField.setText(student.getLastName());
        emailField.setText(student.getEmail() != null ? student.getEmail() : "");
        departmentField.setText(student.getDepartment() != null ? student.getDepartment() : "");
        dobDatePicker.setValue(student.getDateOfBirth());
    }
    
    /**
     * Handle Add Student button
     */
    @FXML
    private void handleAddStudent() {
        try {
            if (!validateInput()) return;
            
            Student student = new Student(
                regNoField.getText().trim(),
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                emailField.getText().trim().isEmpty() ? null : emailField.getText().trim(),
                LocalDate.now()
            );
            
            student.setDateOfBirth(dobDatePicker.getValue());
            student.setDepartment(departmentField.getText().trim().isEmpty() ? null : departmentField.getText().trim());
            
            studentService.saveStudent(student);
            loadStudents();
            clearFields();
            updateStatus("Student added successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error adding student: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Update Student button
     */
    @FXML
    private void handleUpdateStudent() {
        try {
            if (selectedStudent == null) {
                updateStatus("Please select a student to update", "warning");
                return;
            }
            
            if (!validateInput()) return;
            
            selectedStudent.setRegistrationNumber(regNoField.getText().trim());
            selectedStudent.setFirstName(firstNameField.getText().trim());
            selectedStudent.setLastName(lastNameField.getText().trim());
            selectedStudent.setEmail(emailField.getText().trim().isEmpty() ? null : emailField.getText().trim());
            selectedStudent.setDateOfBirth(dobDatePicker.getValue());
            selectedStudent.setDepartment(departmentField.getText().trim().isEmpty() ? null : departmentField.getText().trim());
            
            studentService.updateStudent(selectedStudent);
            loadStudents();
            clearFields();
            updateStatus("Student updated successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error updating student: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Delete Student button
     */
    @FXML
    private void handleDeleteStudent() {
        try {
            if (selectedStudent == null) {
                updateStatus("Please select a student to delete", "warning");
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Student");
            alert.setContentText("Are you sure you want to delete " + selectedStudent.getFullName() + "?");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                studentService.deleteStudent(selectedStudent.getId());
                loadStudents();
                clearFields();
                selectedStudent = null;
                updateStatus("Student deleted successfully", "success");
            }
        } catch (Exception e) {
            updateStatus("Error deleting student: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Clear Fields button
     */
    @FXML
    private void handleClearFields() {
        clearFields();
        selectedStudent = null;
        studentTable.getSelectionModel().clearSelection();
        updateStatus("Fields cleared", "info");
    }
    
    /**
     * Clear all input fields
     */
    private void clearFields() {
        regNoField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        departmentField.clear();
        dobDatePicker.setValue(null);
    }
    
    /**
     * Validate input fields
     */
    private boolean validateInput() {
        if (regNoField.getText().trim().isEmpty()) {
            updateStatus("Registration number is required", "error");
            return false;
        }
        if (firstNameField.getText().trim().isEmpty()) {
            updateStatus("First name is required", "error");
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            updateStatus("Last name is required", "error");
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
