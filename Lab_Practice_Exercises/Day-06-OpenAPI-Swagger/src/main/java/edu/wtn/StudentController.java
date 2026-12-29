package edu.wtn;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;
    private final StudentRepository repository;

    public StudentController(StudentService service, StudentRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "List students")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List students")
    @GetMapping
    public List<Student> list() { return service.all(); }

    @io.swagger.v3.oas.annotations.Operation(summary = "Retrieve student by ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Retrieve student by ID")
    @GetMapping("/{id}")
    public Student get(@PathVariable long id) { return service.get(id); }

    @io.swagger.v3.oas.annotations.Operation(summary = "Create student")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Create student")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody @jakarta.validation.Valid StudentInput input) { return service.create(input); }

    @io.swagger.v3.oas.annotations.Operation(summary = "Update student")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Update student")
    @PutMapping("/{id}")
    public Student update(@PathVariable long id, @RequestBody @jakarta.validation.Valid StudentInput input) {
        return service.update(id, input);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Delete student")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Delete student")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }

    @GetMapping("/search")
    public List<Student> search(@RequestParam(required = false) String department,
                                @RequestParam(required = false) String studentName,
                                @RequestParam(required = false) Integer marksGreaterThan) {
        if (department != null) return repository.findByDepartment(department);
        if (studentName != null) return repository.findByStudentName(studentName);
        if (marksGreaterThan != null) return repository.findByMarksGreaterThan(marksGreaterThan);
        return repository.findAll();
    }

    @GetMapping("/page")
    public org.springframework.data.web.PagedModel<Student> page(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "studentName") String sort,
        @RequestParam(defaultValue = "asc") String direction,
        @RequestParam(required = false) String department) {
        if (page < 0 || size < 1 || size > 100 || !List.of("studentName", "marks", "studentId").contains(sort)
            || !List.of("asc", "desc").contains(direction)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid paging arguments");
        }
        var pageable = org.springframework.data.domain.PageRequest.of(page, size,
            org.springframework.data.domain.Sort.Direction.fromString(direction), sort);
        return new org.springframework.data.web.PagedModel<>(department == null ? repository.findAll(pageable)
            : repository.findByDepartmentIgnoreCase(department, pageable));
    }

    @GetMapping("/achievers")
    public List<Student> achievers(@RequestParam String department, @RequestParam int minimum) {
        return repository.findDepartmentAchievers(department, minimum);
    }

}
