package edu.wtn.faculty;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class FacultyController {
    private final FacultyService service;
    public FacultyController(FacultyService service) { this.service=service; }

    @GetMapping("/faculty") @PreAuthorize("hasRole('ADMIN')")
    public List<Faculty> all() { return service.all(); }

    @GetMapping("/faculty/{id}")
    public Faculty get(@PathVariable long id,Authentication auth) {
        var person=service.get(id);
        Access.ownerOrAdmin(auth,person.email);
        return person;
    }

    @GetMapping("/faculty/me") @PreAuthorize("hasRole('FACULTY')")
    public Faculty me(Authentication auth) { return service.byEmail(auth.getName()); }

    @GetMapping("/faculty/{id}/courses")
    public List<CourseReference> assigned(@PathVariable long id,Authentication auth) {
        Access.ownerOrAdmin(auth,service.get(id).email);
        return service.assigned(id);
    }

    @PostMapping("/faculty") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')")
    public Faculty add(@Valid @RequestBody NewFaculty input) {
        return service.create(input.name(),input.designation(),input.departmentId(),input.email(),input.password());
    }

    @PutMapping("/faculty/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Faculty update(@PathVariable long id,@Valid @RequestBody Profile input) {
        return service.update(id,input.name(),input.designation(),input.departmentId());
    }

    @DeleteMapping("/faculty/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable long id) { service.delete(id); }

    @GetMapping("/internal/faculty/{id}")
    public FacultyReference internal(@PathVariable long id) { return service.reference(service.get(id)); }

    @GetMapping("/internal/faculty/by-email")
    public FacultyReference internalEmail(@RequestParam String email) { return service.reference(service.byEmail(email)); }

    public record NewFaculty(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String designation,
        @Positive long departmentId,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=10,max=72) String password) {}
    public record Profile(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String designation,@Positive long departmentId) {}
}
