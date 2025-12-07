package com.srms.controller;

import com.srms.model.Course;
import com.srms.service.CourseService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.util.ResourceBundle;

@Component
public class CourseController implements Initializable {
    
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }
    
    @FXML
    private TableView<Course> courseTable;
    
    @FXML
    private TableColumn<Course, Long> idColumn;
    
    @FXML
    private TableColumn<Course, String> courseCodeColumn;
    
    @FXML
    private TableColumn<Course, String> courseNameColumn;
    
    @FXML
    private TableColumn<Course, Integer> creditsColumn;
    
    @FXML
    private TableColumn<Course, String> instructorColumn;
    
    @FXML
    private TextField courseCodeField;
    
    @FXML
    private TextField courseNameField;
    
    @FXML
    private TextArea descriptionArea;
    
    @FXML
    private Spinner<Integer> creditsSpinner;
    
    @FXML
    private TextField instructorField;
    
    @FXML
    private TextField prerequisitesField;
    
    @FXML
    private Spinner<Integer> capacitySpinner;
    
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
    
    private Course selectedCourse = null;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupSpinners();
        setupTableColumns();
        loadCourses();
        setupTableSelectionListener();
    }
    
    /**
     * Setup spinners for credits and capacity
     */
    private void setupSpinners() {
        creditsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 3));
        capacitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 50));
    }
    
    /**
     * Setup table columns binding
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        
        courseCodeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCourseCode()));
        
        courseNameColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCourseName()));
        
        creditsColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getCredits()));
        
        instructorColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getInstructor() != null ? cellData.getValue().getInstructor() : ""));
    }
    
    /**
     * Load all courses from database
     */
    private void loadCourses() {
        try {
            courseTable.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
            updateStatus("Courses loaded successfully", "success");
        } catch (Exception e) {
            updateStatus("Error loading courses: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Setup table selection listener
     */
    private void setupTableSelectionListener() {
        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedCourse = newVal;
                populateFields(newVal);
            }
        });
    }
    
    /**
     * Populate fields with selected course data
     */
    private void populateFields(Course course) {
        courseCodeField.setText(course.getCourseCode());
        courseNameField.setText(course.getCourseName());
        descriptionArea.setText(course.getDescription() != null ? course.getDescription() : "");
        creditsSpinner.getValueFactory().setValue(course.getCredits() != null ? course.getCredits() : 3);
        instructorField.setText(course.getInstructor() != null ? course.getInstructor() : "");
        prerequisitesField.setText(course.getPrerequisites() != null ? course.getPrerequisites() : "");
        capacitySpinner.getValueFactory().setValue(course.getCapacity() != null ? course.getCapacity() : 50);
    }
    
    /**
     * Handle Add Course button
     */
    @FXML
    private void handleAddCourse() {
        try {
            if (!validateInput()) return;
            
            Course course = new Course(
                courseCodeField.getText().trim(),
                courseNameField.getText().trim(),
                creditsSpinner.getValue()
            );
            
            course.setDescription(descriptionArea.getText().trim().isEmpty() ? null : descriptionArea.getText().trim());
            course.setInstructor(instructorField.getText().trim().isEmpty() ? null : instructorField.getText().trim());
            course.setPrerequisites(prerequisitesField.getText().trim().isEmpty() ? null : prerequisitesField.getText().trim());
            course.setCapacity(capacitySpinner.getValue());
            
            courseService.saveCourse(course);
            loadCourses();
            clearFields();
            updateStatus("Course added successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error adding course: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Update Course button
     */
    @FXML
    private void handleUpdateCourse() {
        try {
            if (selectedCourse == null) {
                updateStatus("Please select a course to update", "warning");
                return;
            }
            
            if (!validateInput()) return;
            
            selectedCourse.setCourseCode(courseCodeField.getText().trim());
            selectedCourse.setCourseName(courseNameField.getText().trim());
            selectedCourse.setCredits(creditsSpinner.getValue());
            selectedCourse.setDescription(descriptionArea.getText().trim().isEmpty() ? null : descriptionArea.getText().trim());
            selectedCourse.setInstructor(instructorField.getText().trim().isEmpty() ? null : instructorField.getText().trim());
            selectedCourse.setPrerequisites(prerequisitesField.getText().trim().isEmpty() ? null : prerequisitesField.getText().trim());
            selectedCourse.setCapacity(capacitySpinner.getValue());
            
            courseService.updateCourse(selectedCourse);
            loadCourses();
            clearFields();
            updateStatus("Course updated successfully", "success");
        } catch (IllegalArgumentException e) {
            updateStatus("Validation error: " + e.getMessage(), "error");
        } catch (Exception e) {
            updateStatus("Error updating course: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Delete Course button
     */
    @FXML
    private void handleDeleteCourse() {
        try {
            if (selectedCourse == null) {
                updateStatus("Please select a course to delete", "warning");
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Course");
            alert.setContentText("Are you sure you want to delete " + selectedCourse.getCourseName() + "?");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                courseService.deleteCourse(selectedCourse.getId());
                loadCourses();
                clearFields();
                selectedCourse = null;
                updateStatus("Course deleted successfully", "success");
            }
        } catch (Exception e) {
            updateStatus("Error deleting course: " + e.getMessage(), "error");
        }
    }
    
    /**
     * Handle Clear Fields button
     */
    @FXML
    private void handleClearFields() {
        clearFields();
        selectedCourse = null;
        courseTable.getSelectionModel().clearSelection();
        updateStatus("Fields cleared", "info");
    }
    
    /**
     * Clear all input fields
     */
    private void clearFields() {
        courseCodeField.clear();
        courseNameField.clear();
        descriptionArea.clear();
        creditsSpinner.getValueFactory().setValue(3);
        instructorField.clear();
        prerequisitesField.clear();
        capacitySpinner.getValueFactory().setValue(50);
    }
    
    /**
     * Validate input fields
     */
    private boolean validateInput() {
        if (courseCodeField.getText().trim().isEmpty()) {
            updateStatus("Course code is required", "error");
            return false;
        }
        if (courseNameField.getText().trim().isEmpty()) {
            updateStatus("Course name is required", "error");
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
