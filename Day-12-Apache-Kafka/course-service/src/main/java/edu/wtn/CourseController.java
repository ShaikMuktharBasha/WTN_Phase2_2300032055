package edu.wtn;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service) { this.service = service; }

    @GetMapping
    public List<Course> all() { return service.all(); }

    @GetMapping("/{id}")
    public Course get(@PathVariable long id) { return service.get(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Course add(@RequestBody Course value) { return service.save(null, value); }

    @PutMapping("/{id}")
    public Course update(@PathVariable long id, @RequestBody Course value) { return service.save(id, value); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }
}
