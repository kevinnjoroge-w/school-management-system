package com.srms.config;

import com.srms.model.Student;
import com.srms.repository.StudentRepository;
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
    private final Random random = new Random(42);

    public DataSeeder(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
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
    }
}
