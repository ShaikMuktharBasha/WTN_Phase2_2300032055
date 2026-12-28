package edu.wtn.course;


import edu.wtn.common.Contracts.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name="Academic catalogue",description="Departments, courses, faculty assignments and enrollment")
@RestController
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service) { this.service=service; }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /departments")
    @GetMapping({"/departments","/departments/catalogue"})
    public List<Department> departments() { return service.departments(); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /departments/{id}")
    @GetMapping("/departments/{id}")
    public Department department(@PathVariable long id) { return service.department(id); }

    @io.swagger.v3.oas.annotations.Operation(summary="POST /departments")
    @PostMapping("/departments") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Department addDepartment(@Valid @RequestBody DepartmentInput input) { return service.saveDepartment(null,input.code(),input.name()); }

    @io.swagger.v3.oas.annotations.Operation(summary="PUT /departments/{id}")
    @PutMapping("/departments/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Department updateDepartment(@PathVariable long id,@Valid @RequestBody DepartmentInput input) {
        return service.saveDepartment(id,input.code(),input.name());
    }

    @io.swagger.v3.oas.annotations.Operation(summary="DELETE /departments/{id}")
    @DeleteMapping("/departments/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepartment(@PathVariable long id) { service.deleteDepartment(id); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /courses")
    @GetMapping("/courses")
    public List<Course> courses() { return service.courses(); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /courses/{id}")
    @GetMapping("/courses/{id}")
    public Course course(@PathVariable long id) { return service.get(id); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /courses/{id}/students")
    @GetMapping("/courses/{id}/students") @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<StudentReference> roster(@PathVariable long id,Authentication auth) { return service.roster(id,auth); }

    @io.swagger.v3.oas.annotations.Operation(summary="List courses eligible for the current student")
    @GetMapping("/courses/eligible") @PreAuthorize("hasRole('STUDENT')")
    public List<Course> eligible(Authentication auth) { return service.eligible(auth.getName()); }

    @io.swagger.v3.oas.annotations.Operation(summary="POST /courses")
    @PostMapping("/courses") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Course add(@Valid @RequestBody CourseInput input) { return service.saveCourse(null,input); }

    @io.swagger.v3.oas.annotations.Operation(summary="PUT /courses/{id}")
    @PutMapping("/courses/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Course update(@PathVariable long id,@Valid @RequestBody CourseInput input) { return service.saveCourse(id,input); }

    @io.swagger.v3.oas.annotations.Operation(summary="DELETE /courses/{id}")
    @DeleteMapping("/courses/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.deleteCourse(id); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /enrollments")
    @GetMapping("/enrollments") @PreAuthorize("hasRole('ADMIN')")
    public List<Enrollment> enrollments() { return service.allEnrollments(); }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /enrollments/me")
    @GetMapping("/enrollments/me") @PreAuthorize("hasRole('STUDENT')")
    public List<Enrollment> personal(Authentication auth) { return service.personal(auth.getName()); }

    @io.swagger.v3.oas.annotations.Operation(summary="POST /enrollments/{courseId}")
    @PostMapping("/enrollments/{courseId}") @PreAuthorize("hasRole('STUDENT')") @ResponseStatus(HttpStatus.CREATED)
    public Enrollment enroll(@PathVariable long courseId,Authentication auth) { return service.enroll(auth.getName(),courseId); }

    @io.swagger.v3.oas.annotations.Operation(summary="DELETE /enrollments/{courseId}")
    @DeleteMapping("/enrollments/{courseId}") @PreAuthorize("hasRole('STUDENT')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void drop(@PathVariable long courseId,Authentication auth) { service.drop(auth.getName(),courseId); }

    @GetMapping("/internal/courses/{id}")
    public CourseReference internal(@PathVariable long id) { return service.reference(service.get(id)); }

    @GetMapping("/internal/courses")
    public List<CourseReference> catalogue() { return service.courses().stream().map(service::reference).toList(); }

    @GetMapping("/internal/courses/by-faculty/{id}")
    public List<CourseReference> assigned(@PathVariable long id) { return service.coursesFor(id).stream().map(service::reference).toList(); }

    @GetMapping("/internal/departments/{id}")
    public DepartmentReference internalDepartment(@PathVariable long id) {
        var row=service.department(id);
        return new DepartmentReference(row.id,row.name);
    }

    @GetMapping("/internal/enrollments/{course}/{student}")
    public EnrollmentReference internalEnrollment(@PathVariable long course,@PathVariable long student) { return service.enrollment(course,student); }

    public record DepartmentInput(@NotBlank @Pattern(regexp="[A-Za-z0-9-]{2,16}") String code,@NotBlank @Size(max=100) String name) {}
    public record CourseInput(@NotBlank @Pattern(regexp="[A-Za-z0-9-]{2,20}") String code,@NotBlank @Size(max=100) String name,
        @Positive long departmentId,@Min(1) @Max(12) int semester,@Min(1) @Max(30) int credits,
        @Min(1) @Max(1000) int capacity,@Positive Long facultyId,boolean available) {}
}
