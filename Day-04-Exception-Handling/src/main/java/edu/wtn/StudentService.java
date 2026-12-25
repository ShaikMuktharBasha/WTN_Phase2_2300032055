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
    public Student get(long id) { return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id)); }
    public Student create(StudentInput input) { return apply(new Student(), input); }
    public Student update(long id, StudentInput input) { return apply(get(id), input); }

    public void delete(long id) {
        get(id);
        repository.deleteById(id);
    }

    private Student apply(Student student, StudentInput input) {
        if (input.marks() == null || input.marks() < 0 || input.marks() > 100) throw new InvalidMarksException();
        long id = student.studentId == null ? 0 : student.studentId;
        if (repository.existsByEmailIgnoreCaseAndStudentIdNot(input.email(), id)) throw new DuplicateStudentException();
        student.studentName = input.studentName();
        student.department = input.department();
        student.email = input.email();
        student.marks = input.marks() == null ? 0 : input.marks();
        return repository.save(student);
    }
}
