package edu.wtn;


import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) { this.repository = repository; }

    public List<Student> all() { return repository.findAll(); }
    public Student get(long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student " + id + " was not found")); }
    public Student create(StudentInput input) { return apply(new Student(), input); }
    public Student update(long id, StudentInput input) { return apply(get(id), input); }

    public void delete(long id) {
        get(id);
        repository.deleteById(id);
    }

    private Student apply(Student student, StudentInput input) {
        student.studentName = input.studentName();
        student.department = input.department();
        student.email = input.email();
        student.marks = input.marks() == null ? 0 : input.marks();
        return repository.save(student);
    }
}
