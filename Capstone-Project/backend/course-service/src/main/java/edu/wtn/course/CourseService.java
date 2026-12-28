package edu.wtn.course;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class CourseService {
    private final DepartmentRepository departments;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final StudentClient students;
    private final FacultyClient faculty;
    private final Outbox events;

    public CourseService(DepartmentRepository departments,CourseRepository courses,EnrollmentRepository enrollments,
        StudentClient students,FacultyClient faculty,Outbox events) {
        this.departments=departments;this.courses=courses;this.enrollments=enrollments;
        this.students=students;this.faculty=faculty;this.events=events;
    }

    Department department(long id) { return departments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department")); }
    Course get(long id) { return courses.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course")); }
    List<Department> departments() { return departments.findAll(); }
    List<Course> courses() { return courses.findAll(); }
    List<Course> coursesFor(long facultyId) { return courses.findByFacultyId(facultyId); }

    @Transactional
    public Department saveDepartment(Long id,String code,String name) {
        var row=id==null?new Department():department(id);
        row.code=code.strip().toUpperCase(Locale.ROOT);row.name=name.strip();
        return departments.save(row);
    }

    @Transactional
    public void deleteDepartment(long id) {
        if (courses.existsByDepartmentId(id)) throw new ResponseStatusException(CONFLICT,"Remove the department's courses first");
        departments.delete(department(id));
    }

    @Transactional
    public Course saveCourse(Long id,CourseController.CourseInput input) {
        var row=id==null?new Course():locked(id);
        if (id!=null && enrollments.countByCourseIdAndActiveTrue(id)>input.capacity()) {
            throw new ResponseStatusException(CONFLICT,"Capacity is below active enrollment");
        }
        if (id!=null && enrollments.existsByCourseId(id) &&
            (row.department.id!=input.departmentId() || row.semester!=input.semester() || row.credits!=input.credits())) {
            throw new ResponseStatusException(CONFLICT,"Department, term and credits are fixed after the first enrollment");
        }
        if (input.facultyId()!=null && faculty.get(input.facultyId()).departmentId()!=input.departmentId()) {
            throw new ResponseStatusException(BAD_REQUEST,"The faculty member belongs to a different department");
        }
        row.department=department(input.departmentId());
        row.code=input.code().strip().toUpperCase(Locale.ROOT);row.name=input.name().strip();
        row.credits=input.credits();row.semester=input.semester();row.capacity=input.capacity();
        row.facultyId=input.facultyId();row.available=input.available();
        return courses.save(row);
    }

    @Transactional
    public void deleteCourse(long id) {
        var row=locked(id);
        if (enrollments.existsByCourseId(id)) throw new ResponseStatusException(CONFLICT,"A course with enrollment history cannot be deleted");
        courses.delete(row);
    }

    List<Course> eligible(String email) {
        var student=students.byEmail(email);
        return courses().stream().filter(course -> eligible(student,course)
            && enrollments.countByCourseIdAndActiveTrue(course.id)<course.capacity).toList();
    }

    @Transactional
    public Enrollment enroll(String email,long courseId) {
        var student=students.byEmail(email);
        var course=locked(courseId);
        var prior=enrollments.findByStudentIdAndCourseId(student.id(),courseId);
        if (prior.filter(row -> row.active).isPresent()) throw new ResponseStatusException(CONFLICT,"Already enrolled");
        if (!eligible(student,course)) throw new ResponseStatusException(FORBIDDEN,"The course is unavailable for your department or semester");
        if (enrollments.countByCourseIdAndActiveTrue(courseId)>=course.capacity) throw new ResponseStatusException(CONFLICT,"Course is full");
        var row=prior.orElseGet(Enrollment::new);
        row.studentId=student.id();row.course=course;row.active=true;row.enrolledAt=Instant.now();
        events.enqueue("enrollment-events","ENROLLED",email,student.id(),courseId,"Enrolled in "+course.code+".");
        return enrollments.save(row);
    }

    @Transactional
    public void drop(String email,long courseId) {
        var student=students.byEmail(email);
        var course=locked(courseId);
        var row=enrollments.findByStudentIdAndCourseId(student.id(),courseId).filter(value -> value.active)
            .orElseThrow(() -> new ResourceNotFoundException("Active enrollment"));
        row.active=false;
        events.enqueue("enrollment-events","DROPPED",email,student.id(),courseId,"Dropped "+course.code+".");
    }

    List<Enrollment> personal(String email) { return enrollments.findByStudentIdOrderByEnrolledAtDesc(students.byEmail(email).id()); }
    List<Enrollment> allEnrollments() { return enrollments.findAll(); }

    List<StudentReference> roster(long courseId,Authentication auth) {
        var course=get(courseId);
        if (!Access.has(auth,"ADMIN") && !Objects.equals(course.facultyId,faculty.byEmail(auth.getName()).id())) {
            throw new AccessDeniedException("Only the assigned faculty member can access this roster");
        }
        return enrollments.findByCourseIdAndActiveTrue(courseId).stream().map(row -> students.get(row.studentId)).toList();
    }

    EnrollmentReference enrollment(long course,long student) {
        var row=enrollments.findByStudentIdAndCourseId(student,course).orElseThrow(() -> new ResourceNotFoundException("Enrollment"));
        return new EnrollmentReference(student,course,row.active);
    }

    CourseReference reference(Course row) { return new CourseReference(row.id,row.name,row.code,row.department.id,row.semester,row.credits,row.facultyId); }
    private Course locked(long id) { return courses.lock(id).orElseThrow(() -> new ResourceNotFoundException("Course")); }

    static boolean eligible(StudentReference student,Course course) {
        return course.available && course.department.id==student.departmentId() && course.semester==student.semester();
    }

    @Bean
    CommandLineRunner seedCatalogue(@Value("${PORTAL_DEMO_SEED:false}") boolean enabled) {
        return args -> {
            if (!enabled || departments.findByCode("CS").isPresent()) return;
            var department=new Department();
            department.code="CS";department.name="Computer Science";departments.save(department);
            var course=new Course();
            course.code="CS101";course.name="Programming Fundamentals";course.department=department;
            course.available=true;course.credits=4;course.capacity=40;course.semester=1;course.facultyId=1L;
            courses.save(course);
        };
    }
}
