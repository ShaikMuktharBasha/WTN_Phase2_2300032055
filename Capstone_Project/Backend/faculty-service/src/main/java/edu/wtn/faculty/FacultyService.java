package edu.wtn.faculty;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class FacultyService {
    private final FacultyRepository faculty;
    private final AuthClient auth;
    private final CourseClient courses;

    public FacultyService(FacultyRepository faculty,AuthClient auth,CourseClient courses) {
        this.faculty=faculty;this.auth=auth;this.courses=courses;
    }

    List<Faculty> all() { return faculty.findAll(); }
    Faculty get(long id) { return faculty.findById(id).orElseThrow(() -> new ResourceNotFoundException("Faculty member")); }
    Faculty byEmail(String email) { return faculty.findByEmail(Access.email(email)).orElseThrow(() -> new ResourceNotFoundException("Faculty member")); }

    @Transactional
    public Faculty create(String name,String designation,long department,String email,String password) {
        if (faculty.findByEmail(Access.email(email)).isPresent()) throw new ResponseStatusException(CONFLICT,"Faculty email already exists");
        var row=new Faculty();
        row.email=Access.email(email);
        update(row,name,designation,department);
        faculty.flush();
        auth.provision(new AccountProvision(row.email,password));
        return row;
    }

    @Transactional
    public void registerInvited(FacultyRegistration input) {
        String email=Access.email(input.email());
        if (faculty.findByEmail(email).isPresent()) return;
        var row=new Faculty();
        row.email=email;
        update(row,input.name(),input.designation(),input.departmentId());
    }

    @Transactional
    public Faculty update(long id,String name,String designation,long department) {
        var row=get(id);
        if (row.departmentId!=department && !courses.courses(id).isEmpty()) {
            throw new ResponseStatusException(CONFLICT,"Unassign the faculty member from their courses first");
        }
        return update(row,name,designation,department);
    }

    @Transactional
    public void delete(long id) {
        if (!courses.courses(id).isEmpty()) throw new ResponseStatusException(CONFLICT,"Unassign the faculty member from their courses first");
        faculty.delete(get(id));
    }

    List<CourseReference> assigned(long id) { return courses.courses(id); }

    FacultyReference reference(Faculty row) {
        return new FacultyReference(row.id,row.email,row.departmentId,row.name);
    }

    private Faculty update(Faculty row,String name,String designation,long department) {
        courses.department(department);
        row.name=name.strip();row.designation=designation.strip();row.departmentId=department;
        return faculty.save(row);
    }

    @Bean
    CommandLineRunner seedFaculty(@Value("${DEMO_FACULTY_EMAIL:}") String email) {
        return args -> {
            if (!email.isBlank() && faculty.findByEmail(Access.email(email)).isEmpty()) {
                var row=new Faculty();
                row.email=Access.email(email);row.name="Asha Patel";row.designation="Associate Professor";row.departmentId=1;
                faculty.save(row);
            }
        };
    }
}
