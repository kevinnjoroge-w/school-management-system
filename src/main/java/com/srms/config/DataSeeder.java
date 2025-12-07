package com.srms.config;

import com.srms.model.Student;
import com.srms.model.Course;
import com.srms.model.Enrollment;
import com.srms.repository.StudentRepository;
import com.srms.repository.CourseRepository;
import com.srms.repository.EnrollmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("h2")
public class DataSeeder {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final Random random = new Random(42);

    public DataSeeder(StudentRepository studentRepository,
                      CourseRepository courseRepository,
                      EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        long current = studentRepository.count();
        if (current >= 100) {
            System.out.println("DataSeeder: " + current + " students already present — skipping seeding.");
            return;
        }

        int toInsert = (int) (100 - current);
        System.out.println("DataSeeder: inserting " + toInsert + " student records...");

        List<Student> list = new ArrayList<>(toInsert);
        String[] departments = {"Computer Science", "Mathematics", "Business", "Biology", "Physics"};
        String[] firstNames = {"Alice","Bob","Carol","David","Eve","Frank","Grace","Heidi","Ivan","Judy"};
        String[] lastNames = {"Mwangi","Njoroge","Kariuki","Wangari","Otieno","Muriuki","Kimani","Achieng","Kamau","Ouma"};

        for (int i = 1; i <= toInsert; i++) {
            long idx = current + i;
            String reg = String.format("SRMS2025-%04d", idx);
            String first = firstNames[random.nextInt(firstNames.length)];
            String last = lastNames[random.nextInt(lastNames.length)];
            String email = String.format("student%04d@chuka.ac.ke", idx);
            LocalDate enrollmentDate = LocalDate.now().minusDays(random.nextInt(365 * 3));
            String dept = departments[(int) (idx % departments.length)];

            Student s = new Student(reg, first, last, email, enrollmentDate);
            s.setDepartment(dept);
            // optional: set a plausible DOB between 18 and 25 years ago
            int age = 18 + random.nextInt(8);
            s.setDateOfBirth(LocalDate.now().minusYears(age).minusDays(random.nextInt(365)));
            list.add(s);
        }

        studentRepository.saveAll(list);
        System.out.println("DataSeeder: inserted " + list.size() + " students. Total now: " + studentRepository.count());

        // --- Seed sample courses if they don't exist ---
        if (courseRepository.count() == 0) {
            System.out.println("DataSeeder: creating sample courses...");
            List<Course> courses = List.of(
                    new Course("CSC101", "Intro to Computer Science", 3),
                    new Course("CSC102", "Data Structures", 4),
                    new Course("CSC201", "Databases", 3),
                    new Course("MAT101", "Calculus I", 3),
                    new Course("BUS101", "Introduction to Business", 2),
                    new Course("BIO101", "General Biology", 3),
                    new Course("PHY101", "Physics I", 3),
                    new Course("ENG101", "English Composition", 2)
            );
            courseRepository.saveAll(courses);
            System.out.println("DataSeeder: created " + courseRepository.count() + " courses.");
        }

        // --- Enroll each student in 3-5 random courses and assign grades ---
        List<Course> allCourses = courseRepository.findAll();
        List<Student> allStudents = studentRepository.findAll();
        List<Enrollment> enrollmentsToSave = new ArrayList<>();

        for (Student s : allStudents) {
            int take = 3 + random.nextInt(3); // 3-5 courses
            java.util.Set<Course> enrolledCourses = new java.util.HashSet<>();
            
            // shuffle courses via random selection
            int attempts = 0;
            while (enrolledCourses.size() < take && attempts < 50) {
                Course c = allCourses.get(random.nextInt(allCourses.size()));
                attempts++;
                
                // Skip if already enrolled in this course
                if (enrolledCourses.contains(c)) continue;
                
                // Check if enrollment already exists in database
                if (enrollmentRepository.findByStudentAndCourse(s, c).isPresent()) continue;
                
                enrolledCourses.add(c);
                Enrollment e = new Enrollment();
                e.setStudent(s);
                e.setCourse(c);
                e.setEnrollmentDate(s.getEnrollmentDate());
                // grade between 40 and 100
                double g = 40.0 + random.nextDouble() * 60.0;
                java.math.BigDecimal grade = java.math.BigDecimal.valueOf(Math.round(g * 100.0) / 100.0);
                e.setGrade(grade);
                e.setGradeLetterGrade(e.convertToLetterGrade(grade));
                enrollmentsToSave.add(e);
            }
        }

        if (!enrollmentsToSave.isEmpty()) {
            enrollmentRepository.saveAll(enrollmentsToSave);
        }
        System.out.println("DataSeeder: inserted " + enrollmentsToSave.size() + " enrollments.");

        // --- Print sample transcripts for first 3 students ---
        System.out.println("\nDataSeeder: sample transcripts:\n");
        int shown = 0;
        for (Student s : allStudents) {
            if (shown >= 3) break;
            List<Enrollment> ens = enrollmentRepository.findByStudent(s);
            double avg = ens.stream()
                    .filter(e -> e.getGrade() != null)
                    .mapToDouble(e -> e.getGrade().doubleValue())
                    .average().orElse(Double.NaN);

            System.out.println("Student: " + s.getRegistrationNumber() + " - " + s.getFullName() + " (" + s.getDepartment() + ")");
            System.out.println(" Enrolled in " + ens.size() + " courses:");
            for (Enrollment e : ens) {
                System.out.printf("  - %s (%s): %.2f -> %s\n", e.getCourse().getCourseCode(), e.getCourse().getCourseName(), e.getGrade() == null ? 0.0 : e.getGrade().doubleValue(), e.getGradeLetterGrade());
            }
            if (!Double.isNaN(avg)) System.out.printf("  GPA (avg numeric): %.2f\n", avg);
            System.out.println();
            shown++;
        }
    }
}
