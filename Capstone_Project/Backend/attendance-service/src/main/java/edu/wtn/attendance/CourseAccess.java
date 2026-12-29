package edu.wtn.attendance;


import edu.wtn.common.Access;
import edu.wtn.common.Contracts.CourseReference;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class CourseAccess {
    private final CourseClient courses;
    private final FacultyClient faculty;

    public CourseAccess(CourseClient courses,FacultyClient faculty) { this.courses=courses;this.faculty=faculty; }

    CourseReference canTeach(long course,Authentication auth) {
        var reference=courses.get(course);
        if (!Access.has(auth,"ADMIN") && (!Access.has(auth,"FACULTY") ||
            !Objects.equals(reference.facultyId(),faculty.byEmail(auth.getName()).id()))) {
            throw new AccessDeniedException("Only assigned faculty and administrators may manage this course");
        }
        return reference;
    }

    void requireEnrolled(long course,long student) {
        if (!courses.enrollment(course,student).active()) throw new AccessDeniedException("Student is no longer actively enrolled");
    }
}
