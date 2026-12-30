package edu.wtn.demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wtn.auth.AuthController;
import edu.wtn.common.Contracts.*;
import edu.wtn.common.Outbox;
import edu.wtn.course.CourseController;
import edu.wtn.faculty.FacultyController;
import edu.wtn.result.NotificationService;
import edu.wtn.student.StudentController;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Reuse the capstone's internal contracts with direct calls inside the demo process. */
@Configuration(proxyBeanMethods = false)
class LocalServices {
    @Bean
    Students studentLookups(ObjectProvider<StudentController> controller) {
        return new Students(controller);
    }

    @Bean
    Faculties facultyLookups(ObjectProvider<FacultyController> controller) {
        return new Faculties(controller);
    }

    @Bean
    Courses courseLookups(ObjectProvider<CourseController> controller) {
        return new Courses(controller);
    }

    @Bean
    edu.wtn.faculty.AuthClient localFacultyProvisioning(ObjectProvider<AuthController> controller) {
        return account -> controller.getObject().provision(account);
    }

    @Bean
    edu.wtn.auth.FacultyRegistrationClient invitedFaculty(ObjectProvider<FacultyController> controller) {
        return profile -> controller.getObject().registerInvited(profile);
    }

    @Bean
    Outbox localEvents(NotificationService notifications, ObjectMapper json) {
        // No scheduling or Kafka infrastructure is enabled in this process.
        return new Outbox(null, null, json, null) {
            @Override
            public void enqueue(String topic, String type, String email, long studentId, long courseId, String message) {
                try {
                    notifications.receive(json.writeValueAsString(
                        new Event(UUID.randomUUID().toString(), type, email, studentId, courseId, message)));
                } catch (JsonProcessingException error) {
                    throw new IllegalStateException("Could not publish the notification", error);
                }
            }
        };
    }

    record Students(ObjectProvider<StudentController> controller) implements edu.wtn.auth.StudentClient,
        edu.wtn.attendance.StudentClient, edu.wtn.result.StudentClient, edu.wtn.course.StudentClient {
        public StudentReference get(long id) { return controller.getObject().internal(id); }
        public StudentReference byEmail(String email) { return controller.getObject().byEmail(email); }
        public void register(Registration input) { controller.getObject().register(input); }
    }

    record Faculties(ObjectProvider<FacultyController> controller) implements edu.wtn.course.FacultyClient,
        edu.wtn.attendance.FacultyClient, edu.wtn.result.FacultyClient {
        public FacultyReference get(long id) { return controller.getObject().internal(id); }
        public FacultyReference byEmail(String email) { return controller.getObject().internalEmail(email); }
    }

    record Courses(ObjectProvider<CourseController> controller) implements edu.wtn.student.CourseClient,
        edu.wtn.faculty.CourseClient, edu.wtn.attendance.CourseClient, edu.wtn.result.CourseClient {
        public CourseReference get(long id) { return controller.getObject().internal(id); }
        public DepartmentReference department(long id) { return controller.getObject().internalDepartment(id); }
        public List<CourseReference> catalogue() { return controller.getObject().catalogue(); }
        public List<CourseReference> courses(long id) { return controller.getObject().assigned(id); }
        public EnrollmentReference enrollment(long course, long student) {
            return controller.getObject().internalEnrollment(course, student);
        }
    }
}
