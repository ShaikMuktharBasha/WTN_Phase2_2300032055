package edu.wtn;


import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AcademicSeed implements CommandLineRunner {
    private final StudentRepository students;
    private final EntityManager entities;

    public AcademicSeed(StudentRepository students, EntityManager entities) {
        this.students = students;
        this.entities = entities;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (students.count() != 0) return;
        var department = new Department();
        department.name = "Computing";
        entities.persist(department);
        var course = new Course();
        course.code = "CS101";
        course.name = "Programming";
        entities.persist(course);
        var address = new Address();
        address.line = "12 Campus Road";
        address.city = "Hyderabad";
        var student = new Student();
        student.studentName = "Diya Rao";
        student.department = department.name;
        student.departmentRecord = department;
        student.email = "diya@example.edu";
        student.marks = 87;
        student.address = address;
        student.courses.add(course);
        students.save(student);
    }
}
