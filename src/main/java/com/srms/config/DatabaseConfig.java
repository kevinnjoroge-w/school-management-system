package com.srms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@Configuration
@Component
@Profile("mysql")
public class DatabaseConfig {
    
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "srms_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";
    
    /**
     * This method is called after Spring boot application is ready
     * It initializes the database and creates necessary tables
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeDatabase() {
        try {
            // First, create database if it doesn't exist
            createDatabase();
            
            // Then create tables
            createTables();
            
            System.out.println("✓ Database initialization completed successfully!");
        } catch (SQLException e) {
            System.err.println("✗ Error during database initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create the SRMS database if it doesn't exist
     */
    private void createDatabase() throws SQLException {
        String url = String.format("jdbc:mysql://%s:%s", DB_HOST, DB_PORT);
        
        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS " + DB_NAME;
            stmt.execute(createDatabaseSQL);
            System.out.println("✓ Database '" + DB_NAME + "' created or already exists.");
        }
    }
    
    /**
     * Create all necessary tables with proper foreign key constraints
     */
    private void createTables() throws SQLException {
        String url = String.format("jdbc:mysql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);
        
        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            // Create Students table
            String createStudentsTable = """
                CREATE TABLE IF NOT EXISTS students (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    registration_number VARCHAR(50) UNIQUE NOT NULL,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    email VARCHAR(100) UNIQUE,
                    date_of_birth DATE,
                    department VARCHAR(100),
                    enrollment_date DATE NOT NULL,
                    CHARSET utf8mb4,
                    COLLATE utf8mb4_unicode_ci
                )""";
            stmt.execute(createStudentsTable);
            System.out.println("✓ Students table created or already exists.");
            
            // Create Courses table
            String createCoursesTable = """
                CREATE TABLE IF NOT EXISTS courses (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    course_code VARCHAR(50) UNIQUE NOT NULL,
                    course_name VARCHAR(100) NOT NULL,
                    description TEXT,
                    credits INT,
                    prerequisites VARCHAR(255),
                    capacity INT,
                    instructor VARCHAR(100),
                    CHARSET utf8mb4,
                    COLLATE utf8mb4_unicode_ci
                )""";
            stmt.execute(createCoursesTable);
            System.out.println("✓ Courses table created or already exists.");
            
            // Create Enrollments table with foreign keys
            String createEnrollmentsTable = """
                CREATE TABLE IF NOT EXISTS enrollments (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    student_id BIGINT NOT NULL,
                    course_id BIGINT NOT NULL,
                    enrollment_date DATE NOT NULL,
                    grade DECIMAL(3,2),
                    grade_letter_grade VARCHAR(2),
                    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
                    UNIQUE KEY unique_enrollment (student_id, course_id),
                    CHARSET utf8mb4,
                    COLLATE utf8mb4_unicode_ci
                )""";
            stmt.execute(createEnrollmentsTable);
            System.out.println("✓ Enrollments table created or already exists.");
            
        }
    }
    
    /**
     * Get database connection string for Spring Data JPA configuration
     */
    public static String getJdbcUrl() {
        return String.format("jdbc:mysql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);
    }
    
    public static String getDbUser() {
        return DB_USER;
    }
    
    public static String getDbPassword() {
        return DB_PASSWORD;
    }
}
