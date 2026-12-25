package edu.wtn;


import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class StudentRepository {
    private final Map<Long, Student> students = new ConcurrentSkipListMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Student save(Student student) {
        if (student.studentId == null) student.studentId = ids.incrementAndGet();
        students.put(student.studentId, student);
        return student;
    }

    public List<Student> findAll() { return List.copyOf(students.values()); }
    public Optional<Student> findById(long id) { return Optional.ofNullable(students.get(id)); }
    public void deleteById(long id) { students.remove(id); }
}
