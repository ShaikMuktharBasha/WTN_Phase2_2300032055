package edu.wtn.student;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class StudentService {
    private final StudentRepository students;
    private final CourseClient courses;
    private final Outbox events;
    private final CircuitBreakerRegistry breakers;

    public StudentService(StudentRepository students,CourseClient courses,Outbox events,CircuitBreakerRegistry breakers) {
        this.students=students;this.courses=courses;this.events=events;this.breakers=breakers;
    }

    Student get(long id) { return students.findById(id).orElseThrow(StudentNotFoundException::new); }
    Student byEmail(String email) { return students.findByEmail(Access.email(email)).orElseThrow(StudentNotFoundException::new); }

    Page<Student> search(String query,Long department,int page,int size,String sort,String direction) {
        if (page<0 || size<1 || size>100 || !Set.of("studentName","rollNumber","email","semester","id").contains(sort)
            || !Set.of("asc","desc").contains(direction)) throw new ResponseStatusException(BAD_REQUEST,"Invalid page or sort options");
        return students.search(query.strip().toLowerCase(Locale.ROOT),department,
            PageRequest.of(page,size,Sort.Direction.fromString(direction),sort));
    }

    @Transactional
    public Student create(Registration input,boolean retry) {
        var existing=students.findByEmail(Access.email(input.email()));
        if (existing.isPresent() && retry && existing.get().portalRegistration && existing.get().rollNumber.equalsIgnoreCase(input.rollNumber())) return existing.get();
        if (existing.isPresent()) throw new DuplicateStudentException();
        var profile=new Student();
        profile.portalRegistration=retry;
        var student=save(profile,input);
        events.enqueue("student-events","STUDENT_REGISTERED",student.email,student.id,0,"Your student profile is ready.");
        return student;
    }

    @Transactional
    public Student update(long id,Registration input) {
        var student=get(id);
        if (!student.email.equals(Access.email(input.email()))) throw new ResponseStatusException(BAD_REQUEST,"Account email is immutable");
        return save(student,input);
    }

    @Transactional
    public Student profile(String email,String name,String gender,String phone,String address) {
        var student=byEmail(email);
        updateProfile(student,name,gender,phone,address);
        return students.save(student);
    }

    private Student save(Student student,Registration input) {
        courses.department(input.departmentId());
        String roll=input.rollNumber().toUpperCase(Locale.ROOT);
        if (students.existsByRollNumberAndIdNot(roll,student.id==null?0:student.id)) throw new DuplicateStudentException();
        student.email=Access.email(input.email());
        student.rollNumber=roll;student.departmentId=input.departmentId();student.semester=input.semester();
        updateProfile(student,input.studentName(),input.gender(),input.phone(),input.address());
        return students.save(student);
    }

    private void updateProfile(Student student,String name,String gender,String phone,String address) {
        student.studentName=name.strip();student.gender=gender.strip();student.phone=phone;
        if (address==null || address.isBlank()) student.address=null;
        else {
            if (student.address==null) student.address=new Address();
            student.address.line=address.strip();
        }
    }

    @Transactional
    public void delete(long id) { students.delete(get(id)); }

    List<CourseReference> catalogue() {
        try { return breakers.circuitBreaker("courses").executeSupplier(courses::catalogue); }
        catch (feign.FeignException | io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE,"Course catalogue temporarily unavailable",e);
        }
    }

    StudentReference reference(Student value) {
        return new StudentReference(value.id,value.email,value.departmentId,value.semester,value.studentName);
    }

    @Bean
    CommandLineRunner seedStudent(@Value("${DEMO_STUDENT_EMAIL:}") String email) {
        return args -> {
            if (!email.isBlank() && students.findByEmail(Access.email(email)).isEmpty()) {
                var student=new Student();
                student.email=Access.email(email);student.rollNumber="DEMO-2026";student.studentName="Diya Rao";
                student.gender="Female";student.departmentId=1;student.semester=1;students.save(student);
            }
        };
    }
}
