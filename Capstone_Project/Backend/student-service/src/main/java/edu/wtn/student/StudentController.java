package edu.wtn.student;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name="Students",description="Student directory, profiles and a discovery-backed course catalogue")
@RestController
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service=service; }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /students")
    @GetMapping("/students") @PreAuthorize("hasRole('ADMIN')")
    public PagedModel<Student> students(@RequestParam(defaultValue="") String query,@RequestParam(required=false) Long department,
        @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
        @RequestParam(defaultValue="studentName") String sort,@RequestParam(defaultValue="asc") String direction) {
        return new PagedModel<>(service.search(query,department,page,size,sort,direction));
    }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /students/{id}")
    @GetMapping("/students/{id}") @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public Student student(@PathVariable long id,Authentication auth) {
        var value=service.get(id);
        Access.ownerOrAdmin(auth,value.email);
        return value;
    }

    @io.swagger.v3.oas.annotations.Operation(summary="POST /students")
    @PostMapping("/students") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')")
    public Student create(@Valid @RequestBody Registration input) { return service.create(input,false); }

    @io.swagger.v3.oas.annotations.Operation(summary="PUT /students/{id}")
    @PutMapping("/students/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Student update(@PathVariable long id,@Valid @RequestBody Registration input) { return service.update(id,input); }

    @io.swagger.v3.oas.annotations.Operation(summary="DELETE /students/{id}")
    @DeleteMapping("/students/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable long id) { service.delete(id); }

    @io.swagger.v3.oas.annotations.Operation(summary="Read or edit your student profile")
    @GetMapping("/students/me") @PreAuthorize("hasRole('STUDENT')")
    public Student me(Authentication auth) { return service.byEmail(auth.getName()); }

    @io.swagger.v3.oas.annotations.Operation(summary="Read or edit your student profile")
    @PutMapping("/students/me") @PreAuthorize("hasRole('STUDENT')")
    public Student profile(@Valid @RequestBody Profile input,Authentication auth) {
        return service.profile(auth.getName(),input.studentName(),input.gender(),input.phone(),input.address());
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Read the course catalogue through discovery")
    @GetMapping("/students/catalogue")
    public List<CourseReference> catalogue() { return service.catalogue(); }

    @GetMapping("/internal/students/{id}")
    public StudentReference internal(@PathVariable long id) { return service.reference(service.get(id)); }

    @GetMapping("/internal/students/by-email")
    public StudentReference byEmail(@RequestParam String email) { return service.reference(service.byEmail(email)); }

    @PostMapping("/internal/students/registration") @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Registration input) { service.create(input,true); }

    public record Profile(@NotBlank @Size(max=100) String studentName,@NotBlank @Size(max=32) String gender,
        @Size(max=25) String phone,@Size(max=255) String address) {}
}
