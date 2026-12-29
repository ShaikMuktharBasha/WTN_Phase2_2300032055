package edu.wtn.course;


import edu.wtn.common.Contracts.StudentReference;
import edu.wtn.common.Outbox;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentTest {
    @Mock DepartmentRepository departments;
    @Mock CourseRepository courses;
    @Mock EnrollmentRepository enrollments;
    @Mock StudentClient students;
    @Mock FacultyClient faculty;
    @Mock Outbox events;
    @InjectMocks CourseService service;

    private Course course(int semester) {
        var course=new Course();
        course.id=2L;course.department=new Department();course.department.id=5L;
        course.semester=semester;course.capacity=10;course.available=true;course.code="CS101";
        when(students.byEmail("student@example.edu")).thenReturn(new StudentReference(1,"student@example.edu",5,1,"Diya"));
        when(courses.lock(2)).thenReturn(Optional.of(course));
        return course;
    }

    @Test void rejectsWrongSemester() {
        course(2);
        assertEquals(403,assertThrows(ResponseStatusException.class,()->service.enroll("student@example.edu",2)).getStatusCode().value());
        verify(events,never()).enqueue(anyString(),anyString(),anyString(),anyLong(),anyLong(),anyString());
    }

    @Test void rejectsDuplicateActiveEnrollment() {
        course(1);
        var prior=new Enrollment();prior.active=true;
        when(enrollments.findByStudentIdAndCourseId(1,2)).thenReturn(Optional.of(prior));
        assertEquals(409,assertThrows(ResponseStatusException.class,()->service.enroll("student@example.edu",2)).getStatusCode().value());
    }

    @Test void enforcesCapacity() {
        course(1);
        when(enrollments.countByCourseIdAndActiveTrue(2)).thenReturn(10L);
        assertEquals(409,assertThrows(ResponseStatusException.class,()->service.enroll("student@example.edu",2)).getStatusCode().value());
    }

    @Test void enrollsEligibleStudentAndPublishesEvent() {
        course(1);
        when(enrollments.save(any(Enrollment.class))).thenAnswer(call->call.getArgument(0));
        assertTrue(service.enroll("student@example.edu",2).active);
        verify(events).enqueue("enrollment-events","ENROLLED","student@example.edu",1,2,"Enrolled in CS101.");
    }
}
