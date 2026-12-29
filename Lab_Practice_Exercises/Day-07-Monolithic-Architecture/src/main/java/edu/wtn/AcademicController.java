package edu.wtn;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class AcademicController {
    private final AcademicService service;

    public AcademicController(AcademicService service) { this.service = service; }

    @GetMapping("/departments")
    public List<Department> departments() { return service.all(Department.class); }

    @PostMapping("/departments")
    public Department department(@RequestBody Department department) { return service.add(department); }

    @GetMapping("/courses")
    public List<Course> courses() { return service.all(Course.class); }

    @PostMapping("/courses")
    public Course course(@RequestBody Course course) { return service.add(course); }

    @GetMapping("/marks")
    public List<Marks> marks() { return service.all(Marks.class); }

    @PostMapping("/marks")
    public Marks assess(@RequestBody Score input) { return service.assess(input.studentId(), input.courseId(), input.score()); }

    public record Score(long studentId, long courseId, int score) {}
}
