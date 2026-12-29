package edu.wtn;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AssessmentService {
    private final AssessmentRepository repository;
    public AssessmentService(AssessmentRepository repository) { this.repository = repository; }
    public List<Assessment> all() { return repository.findAll(); }

    public Assessment get(long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Assessment save(Long id, Assessment value) {
        if (value.studentId <= 0 || value.courseId <= 0 || value.score < 0 || value.score > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid marks values");
        if (id != null) get(id);
        value.id = id;
        return repository.save(value);
    }

    public void delete(long id) {
        get(id);
        repository.deleteById(id);
    }
}
