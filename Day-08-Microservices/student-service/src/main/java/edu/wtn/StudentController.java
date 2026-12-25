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

    @GetMapping
    public List<Student> list() { return service.all(); }

    @GetMapping("/{id}")
    public Student get(@PathVariable long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody StudentInput input) { return service.create(input); }

    @PutMapping("/{id}")
    public Student update(@PathVariable long id, @RequestBody StudentInput input) {
        return service.update(id, input);
    }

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

}
