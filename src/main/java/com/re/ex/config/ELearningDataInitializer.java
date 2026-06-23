package com.re.ex.config;

import com.re.ex.entity.*;
import com.re.ex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ELearningDataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (studentRepository.findByEmail("student@example.com").isEmpty()) {
            Student student = studentRepository.save(Student.builder()
                    .email("student@example.com")
                    .password(passwordEncoder.encode("password123"))
                    .fullName("John Doe")
                    .active(true)
                    .build());

            Course javaCourse = courseRepository.save(Course.builder()
                    .title("Java Programming")
                    .totalLessons(10)
                    .build());

            Course springCourse = courseRepository.save(Course.builder()
                    .title("Spring Boot Advanced")
                    .totalLessons(12)
                    .build());

            Course dbCourse = courseRepository.save(Course.builder()
                    .title("Database Design")
                    .totalLessons(8)
                    .build());

            enrollmentRepository.save(Enrollment.builder()
                    .student(student)
                    .course(javaCourse)
                    .lessonsCompleted(10)
                    .enrolledDate(LocalDateTime.now().minusMonths(2))
                    .build());

            enrollmentRepository.save(Enrollment.builder()
                    .student(student)
                    .course(springCourse)
                    .lessonsCompleted(6)
                    .enrolledDate(LocalDateTime.now().minusMonths(1))
                    .build());

            enrollmentRepository.save(Enrollment.builder()
                    .student(student)
                    .course(dbCourse)
                    .lessonsCompleted(8)
                    .enrolledDate(LocalDateTime.now().minusWeeks(2))
                    .build());
        }
    }
}
