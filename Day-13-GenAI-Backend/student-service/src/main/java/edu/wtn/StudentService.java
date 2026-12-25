package edu.wtn;


import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repository;
    private final StudentEvents events;

    public StudentService(StudentRepository repository, StudentEvents events) {
        this.repository = repository;
        this.events = events;
    }

    public List<Student> all() { return repository.findAll(); }
    public Student get(long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student " + id + " was not found")); }
    @org.springframework.transaction.annotation.Transactional
    public Student create(StudentInput input) {
        Student student = apply(new Student(), input);
        events.registered(student.studentId);
        return student;
    }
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
