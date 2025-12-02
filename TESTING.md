# SRMS Testing Guide

**Project:** Student Records Management System  
**Date:** December 2024  
**Purpose:** Comprehensive testing documentation

---

## 1. Testing Strategy

### 1.1 Test Pyramid

```
         /\
        /  \
       /    \  End-to-End (Manual UI)
      /______\
     /        \
    /          \  Integration Tests
   /____________\
  /              \
 /                \ Unit Tests
/__________________\
  (Base - Most)    (Top - Least)
```

### 1.2 Test Coverage Goals

- **Unit Tests:** 80%+ (Service/Repository methods)
- **Integration Tests:** 60%+ (Controller/Service interaction)
- **E2E Tests:** 100% (Critical user workflows)

---

## 2. Unit Testing

### 2.1 Student Service Tests

**Test File:** `src/test/java/com/srms/service/StudentServiceTest.java`

```java
@SpringBootTest
@DataJpaTest
public class StudentServiceTest {
    
    @Autowired
    private StudentService studentService;
    
    @MockBean
    private StudentRepository studentRepository;
    
    // Test Cases
    
    @Test
    public void testSaveStudentValid() {
        // ARRANGE
        Student student = new Student("STU001", "John", "Doe", 
            "john@uni.ac.ke", LocalDate.now());
        
        // ACT
        when(studentRepository.save(student)).thenReturn(student);
        Student saved = studentService.saveStudent(student);
        
        // ASSERT
        assertNotNull(saved);
        assertEquals("STU001", saved.getRegistrationNumber());
        verify(studentRepository, times(1)).save(student);
    }
    
    @Test
    public void testSaveStudentMissingRegNo() {
        // ARRANGE
        Student invalid = new Student();
        invalid.setFirstName("John");
        invalid.setLastName("Doe");
        
        // ACT & ASSERT
        assertThrows(IllegalArgumentException.class, 
            () -> studentService.saveStudent(invalid));
    }
    
    @Test
    public void testGetStudentByRegistrationNumber() {
        // ARRANGE
        Student student = new Student("STU001", "Jane", "Smith", null, LocalDate.now());
        when(studentRepository.findByRegistrationNumber("STU001"))
            .thenReturn(Optional.of(student));
        
        // ACT
        Optional<Student> result = studentService
            .getStudentByRegistrationNumber("STU001");
        
        // ASSERT
        assertTrue(result.isPresent());
        assertEquals("STU001", result.get().getRegistrationNumber());
    }
    
    @Test
    public void testGetStudentByEmail() {
        // Test email lookup
        // ...
    }
    
    @Test
    public void testDeleteStudent() {
        // Test deletion with verification
        // ...
    }
    
    @Test
    public void testUpdateStudent() {
        // Test student update
        // ...
    }
}
```

### 2.2 Course Service Tests

**Test Cases:**
- Create valid course
- Validate credit range (1-6)
- Search by course code
- Update course details
- Delete course
- Handle invalid inputs

### 2.3 Enrollment Service Tests

**Test Cases:**
- Enroll student in course
- Prevent duplicate enrollment
- Update grade (0-100)
- Letter grade conversion (A-F)
- Remove student from course
- Get course roster
- Get student transcript

### 2.4 Validation Tests

```java
@Test
public void testEmailValidation() {
    assertTrue(isValidEmail("user@example.com"));
    assertTrue(isValidEmail("student@uni.ac.ke"));
    assertFalse(isValidEmail("invalid.email"));
    assertFalse(isValidEmail("@example.com"));
}

@Test
public void testGradeValidation() {
    assertThrows(IllegalArgumentException.class, 
        () -> validateGrade(new BigDecimal("-1")));
    assertThrows(IllegalArgumentException.class, 
        () -> validateGrade(new BigDecimal("101")));
    // Valid grades
    validateGrade(new BigDecimal("0"));    // OK
    validateGrade(new BigDecimal("100"));  // OK
    validateGrade(new BigDecimal("85.5")); // OK
}

@Test
public void testGradeConversion() {
    assertEquals("A", convertToLetterGrade(new BigDecimal("90")));
    assertEquals("B", convertToLetterGrade(new BigDecimal("75")));
    assertEquals("C", convertToLetterGrade(new BigDecimal("65")));
    assertEquals("D", convertToLetterGrade(new BigDecimal("50")));
    assertEquals("F", convertToLetterGrade(new BigDecimal("40")));
}
```

### 2.5 Running Unit Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=StudentServiceTest

# Run specific test method
mvn test -Dtest=StudentServiceTest#testSaveStudentValid

# Run with coverage report
mvn test jacoco:report

# View coverage: target/site/jacoco/index.html
```

---

## 3. Integration Testing

### 3.1 Controller Integration Tests

**Test File:** `src/test/java/com/srms/controller/StudentControllerTest.java`

```java
@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class StudentControllerTest {
    
    @Autowired
    private StudentController controller;
    
    @MockBean
    private StudentService studentService;
    
    @Test
    public void testHandleAddStudentSuccess() {
        // ARRANGE
        Student student = new Student("STU001", "John", "Doe", null, LocalDate.now());
        when(studentService.getAllStudents()).thenReturn(Arrays.asList(student));
        
        // ACT
        controller.handleAddStudent();
        
        // ASSERT
        verify(studentService, times(1)).saveStudent(any());
        assertEquals(1, controller.studentTable.getItems().size());
    }
    
    @Test
    public void testHandleDeleteStudentConfirmed() {
        // Test delete with confirmation dialog
        // ...
    }
}
```

### 3.2 Repository Integration Tests

**Test File:** `src/test/java/com/srms/repository/StudentRepositoryTest.java`

```java
@SpringBootTest
public class StudentRepositoryTest {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Test
    @Transactional
    public void testFindByRegistrationNumber() {
        // ARRANGE
        Student student = new Student("STU001", "John", "Doe", null, LocalDate.now());
        entityManager.persistAndFlush(student);
        
        // ACT
        Optional<Student> found = studentRepository
            .findByRegistrationNumber("STU001");
        
        // ASSERT
        assertTrue(found.isPresent());
        assertEquals("John", found.get().getFirstName());
    }
    
    @Test
    @Transactional
    public void testFindByDepartment() {
        // Test department search
        // ...
    }
    
    @Test
    @Transactional
    public void testUniqueConstraint() {
        // Test duplicate registration number rejection
        Student s1 = new Student("STU001", "John", "Doe", null, LocalDate.now());
        Student s2 = new Student("STU001", "Jane", "Smith", null, LocalDate.now());
        
        entityManager.persistAndFlush(s1);
        assertThrows(DataIntegrityViolationException.class, 
            () -> entityManager.persistAndFlush(s2));
    }
}
```

### 3.3 Database Integration Tests

```java
@SpringBootTest
public class DatabaseIntegrationTest {
    
    @Autowired
    private StudentRepository studentRepo;
    
    @Autowired
    private CourseRepository courseRepo;
    
    @Autowired
    private EnrollmentRepository enrollmentRepo;
    
    @Test
    @Transactional
    public void testCascadeDelete() {
        // ARRANGE: Create student with enrollments
        Student student = new Student("STU001", "John", "Doe", null, LocalDate.now());
        Course course = new Course("CS101", "Programming", 3);
        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        
        studentRepo.save(student);
        courseRepo.save(course);
        enrollmentRepo.save(enrollment);
        
        // ACT: Delete student
        studentRepo.deleteById(student.getId());
        
        // ASSERT: Enrollment should also be deleted
        Optional<Enrollment> found = enrollmentRepo.findById(enrollment.getId());
        assertFalse(found.isPresent());
    }
    
    @Test
    @Transactional
    public void testUniqueEnrollment() {
        // Test duplicate enrollment prevention
        Student student = new Student("STU001", "John", "Doe", null, LocalDate.now());
        Course course = new Course("CS101", "Programming", 3);
        
        studentRepo.save(student);
        courseRepo.save(course);
        
        Enrollment e1 = new Enrollment(student, course, LocalDate.now());
        enrollmentRepo.save(e1);
        
        Enrollment e2 = new Enrollment(student, course, LocalDate.now());
        assertThrows(DataIntegrityViolationException.class, 
            () -> enrollmentRepo.save(e2));
    }
}
```

---

## 4. Manual End-to-End Testing

### 4.1 Test Environment Setup

**Prerequisites:**
- MySQL running and accessible
- Application compiled: `mvn clean install`
- Database credentials configured

**Check MySQL:**
```bash
mysql -u root -p
mysql> SHOW DATABASES;
mysql> SELECT COUNT(*) FROM srms_db.students;
mysql> exit;
```

### 4.2 Test Scenarios

#### Scenario 1: Complete Student Lifecycle
```
1. Launch application
   ✓ Main window appears
   ✓ Students tab loads
   ✓ Status shows "Students loaded successfully"

2. Add new student
   ✓ Fill form: STU001, John, Doe, john@uni.ac.ke
   ✓ Click "Add Student"
   ✓ Green success message
   ✓ Student appears in table

3. Update student
   ✓ Click student in table
   ✓ Form populated
   ✓ Change email to john.doe@uni.ac.ke
   ✓ Click "Update"
   ✓ Verify in table

4. Add duplicate (should fail)
   ✓ Fill form: STU001, Jane, Smith
   ✓ Click "Add Student"
   ✓ Red error message "duplicate"

5. Delete student
   ✓ Click student
   ✓ Click "Delete"
   ✓ Confirm dialog appears
   ✓ Click OK
   ✓ Student removed from table

6. Clear form
   ✓ Click "Clear"
   ✓ All fields empty
   ✓ Table selection cleared
```

#### Scenario 2: Course Management
```
1. Navigate to Courses tab
   ✓ Empty table initially
   ✓ Form ready

2. Add courses
   ✓ Add: CS101, Introduction to Programming, 3 credits
   ✓ Add: CS102, Data Structures, 4 credits
   ✓ Add: MATH101, Calculus I, 3 credits
   ✓ Verify all in table

3. Update course
   ✓ Select CS101
   ✓ Change capacity to 40
   ✓ Update
   ✓ Verify change in table

4. Validate credit range
   ✓ Try credits = 0 (should fail)
   ✓ Try credits = 7 (should fail)
   ✓ Try credits = 1 (success)
   ✓ Try credits = 6 (success)
```

#### Scenario 3: Enrollment Workflow
```
1. Navigate to Enrollments tab
   ✓ Student dropdown populated
   ✓ Course dropdown populated

2. Enroll student
   ✓ Select: John Doe
   ✓ Select: CS101
   ✓ Click "Enroll Student"
   ✓ Green success message
   ✓ Enrollment appears in table

3. Try duplicate enrollment
   ✓ Select same: John Doe, CS101
   ✓ Click "Enroll Student"
   ✓ Red error: "already enrolled"

4. Enroll multiple
   ✓ Enroll John Doe in CS102
   ✓ Enroll John Doe in MATH101
   ✓ Verify 3 enrollments in table

5. Update grade
   ✓ Select enrollment (John → CS101)
   ✓ Enter grade: 85
   ✓ Click "Update Grade"
   ✓ Green success
   ✓ Grade displayed in table

6. Validate grade range
   ✓ Try grade = -1 (should fail)
   ✓ Try grade = 101 (should fail)
   ✓ Try grade = 0 (success)
   ✓ Try grade = 100 (success)

7. Remove enrollment
   ✓ Select enrollment
   ✓ Click "Remove"
   ✓ Confirm dialog
   ✓ Click OK
   ✓ Enrollment removed
```

#### Scenario 4: Reports Generation
```
1. Generate Student Transcript
   ✓ Navigate to Reports tab
   ✓ Select: John Doe
   ✓ Click "Generate Transcript"
   ✓ Verify output contains:
     - Student name
     - Enrollment date
     - All courses with grades
     - GPA calculation
   ✓ Test export to CSV

2. Generate Course Roster
   ✓ Select: CS101
   ✓ Click "Generate Roster"
   ✓ Verify output contains:
     - Course code and name
     - All enrolled students
     - Enrollment count
   ✓ Test export to CSV

3. Test with no data
   ✓ Select student with no enrollments
   ✓ Generate transcript
   ✓ Should show "No courses enrolled"
   
   ✓ Select course with no students
   ✓ Generate roster
   ✓ Should show "No students enrolled"
```

#### Scenario 5: Data Validation
```
1. Student validation
   ✓ RegNo empty → Error
   ✓ FirstName empty → Error
   ✓ LastName empty → Error
   ✓ Invalid email format → Error
   ✓ Valid email → Success

2. Course validation
   ✓ CourseCode empty → Error
   ✓ CourseName empty → Error
   ✓ Credits < 1 → Error
   ✓ Credits > 6 → Error
   ✓ Valid data → Success

3. Grade validation
   ✓ Grade < 0 → Error
   ✓ Grade > 100 → Error
   ✓ Valid grades (0-100) → Success
```

#### Scenario 6: Performance Test (Optional)
```
1. Bulk add students
   ✓ Create 100 students programmatically
   ✓ Application remains responsive
   ✓ Table displays all

2. Bulk add courses
   ✓ Create 50 courses
   ✓ Dropdowns populate quickly

3. Bulk enrollments
   ✓ Create 500 enrollments
   ✓ Table loads in reasonable time
```

### 4.3 Test Execution Checklist

**Pre-Test:**
- [ ] MySQL running
- [ ] Application compiled
- [ ] database credentials correct
- [ ] Logs ready to review

**During Test:**
- [ ] Document any errors
- [ ] Note UI responsiveness
- [ ] Check database integrity
- [ ] Monitor for exceptions

**Post-Test:**
- [ ] Verify data in MySQL
- [ ] Check generated reports
- [ ] Review application logs
- [ ] Document results

---

## 5. Database Verification Tests

### 5.1 Verify Tables Created

```bash
mysql -u root -p srms_db

SHOW TABLES;
# Should show: students, courses, enrollments

DESCRIBE students;
DESCRIBE courses;
DESCRIBE enrollments;

# Check constraints
SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_NAME = 'enrollments';
```

### 5.2 Verify Data Integrity

```bash
# Check foreign keys work
SELECT * FROM enrollments;
# All student_id should exist in students table

# Check unique constraints
INSERT INTO students (registration_number, first_name, last_name, enrollment_date)
VALUES ('TEST001', 'Test', 'User', NOW());

# Should fail due to unique constraint:
INSERT INTO students (registration_number, first_name, last_name, enrollment_date)
VALUES ('TEST001', 'Another', 'User', NOW());

# Check cascading delete
SELECT * FROM enrollments WHERE student_id = 1;
DELETE FROM students WHERE id = 1;
SELECT * FROM enrollments;  # Should be empty
```

---

## 6. Test Report Template

**Test Execution Report**
```
Date: [DATE]
Tester: [NAME]
Build: [VERSION]
Status: PASS / FAIL

Test Environment:
- OS: Windows/Mac/Linux
- Java: 17.x
- MySQL: 8.0.x
- Maven: 3.8.x

Test Results:
┌─────────────────────────┬──────────┬────────┐
│ Test Case               │ Status   │ Notes  │
├─────────────────────────┼──────────┼────────┤
│ Add Student             │ PASS ✓   │        │
│ Update Student          │ PASS ✓   │        │
│ Delete Student          │ PASS ✓   │        │
│ Add Course              │ PASS ✓   │        │
│ Enroll Student          │ PASS ✓   │        │
│ Update Grade            │ PASS ✓   │        │
│ Generate Transcript     │ PASS ✓   │        │
│ Generate Roster         │ PASS ✓   │        │
│ Database Initialization │ PASS ✓   │        │
│ Constraint Validation   │ PASS ✓   │        │
└─────────────────────────┴──────────┴────────┘

Issues Found: NONE / [list issues]

Performance Notes:
- UI Responsiveness: Good
- Database Speed: Good
- Report Generation: 2-3 seconds

Conclusion: Application ready for production ✓
```

---

## 7. Continuous Integration (CI) Testing

### 7.1 GitHub Actions Workflow

**.github/workflows/tests.yml**
```yaml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      mysql:
        image: mysql:8.0
        options: >
          --health-cmd="mysqladmin ping"
          --health-interval=10s
          --health-timeout=5s
          --health-retries=3
        env:
          MYSQL_ROOT_PASSWORD: password
          MYSQL_DATABASE: srms_db
    
    steps:
      - uses: actions/checkout@v2
      
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
          distribution: 'adopt'
      
      - name: Build and test
        run: mvn clean test
```

---

## 8. Coverage Analysis

### 8.1 Generate Coverage Report

```bash
# Add to pom.xml build section
mvn test jacoco:report

# Open report
# target/site/jacoco/index.html
```

### 8.2 Coverage Goals

| Component | Target | Current |
|-----------|--------|---------|
| Service | 80%+ | TBD |
| Repository | 70%+ | TBD |
| Controller | 60%+ | TBD |
| Model | 40%+ | TBD |

---

## 9. Known Limitations & Future Tests

- [ ] No authentication testing
- [ ] No performance/load testing
- [ ] No security penetration testing
- [ ] No mobile/responsive testing
- [ ] No accessibility testing

---

**Testing Status:** Comprehensive ✅  
**Last Updated:** December 2024
