package edu.wtn.demo;

import edu.wtn.common.ApiErrors;
import edu.wtn.course.CourseRepository;
import edu.wtn.course.DepartmentRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.context.annotation.Import;

@SpringBootApplication(
    scanBasePackages = {"edu.wtn.demo", "edu.wtn.auth", "edu.wtn.student", "edu.wtn.course",
        "edu.wtn.faculty", "edu.wtn.attendance", "edu.wtn.result"},
    nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class,
    exclude = KafkaAutoConfiguration.class
)
@org.springframework.boot.autoconfigure.domain.EntityScan(basePackages = "edu.wtn")
@org.springframework.data.jpa.repository.config.EnableJpaRepositories(
    basePackages = {"edu.wtn.auth", "edu.wtn.student", "edu.wtn.course", "edu.wtn.faculty", "edu.wtn.attendance", "edu.wtn.result"}
)
@Import(ApiErrors.class)
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.ofDefaults();
    }

    private edu.wtn.course.Department createDepartment(DepartmentRepository departments) {
        var department = new edu.wtn.course.Department();
        department.code = "CS";
        department.name = "Computer Science";
        return departments.save(department);
    }

    @Bean
    CommandLineRunner seedDemoCatalogue(DepartmentRepository departments, CourseRepository courses) {
        return args -> {
            var department = departments.findByCode("CS").orElseGet(() ->
                createDepartment(departments));
            if (courses.count() == 0) {
                var course = new edu.wtn.course.Course();
                course.code = "CS101";
                course.name = "Programming Fundamentals";
                course.department = department;
                course.semester = 1;
                course.credits = 4;
                course.capacity = 30;
                course.available = true;
                courses.save(course);
            }
        };
    }
}
