package edu.wtn;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/marks")
public class AssessmentController {
    private final AssessmentService service;
    public AssessmentController(AssessmentService service) { this.service = service; }

    @GetMapping
    public List<Assessment> all() { return service.all(); }

    @GetMapping("/{id}")
    public Assessment get(@PathVariable long id) { return service.get(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Assessment add(@RequestBody Assessment value) { return service.save(null, value); }

    @PutMapping("/{id}")
    public Assessment update(@PathVariable long id, @RequestBody Assessment value) { return service.save(id, value); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }
}
