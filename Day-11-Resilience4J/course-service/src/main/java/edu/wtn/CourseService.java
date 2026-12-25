package edu.wtn;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository repository;
    public CourseService(CourseRepository repository) { this.repository = repository; }
    public List<Course> all() { return repository.findAll(); }

    public Course get(long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Course save(Long id, Course value) {
        if (value.credits < 1 || value.code == null || value.code.isBlank() || value.title == null || value.title.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid course values");
        if (id != null) get(id);
        value.id = id;
        return repository.save(value);
    }

    public void delete(long id) {
        get(id);
        repository.deleteById(id);
    }
}
