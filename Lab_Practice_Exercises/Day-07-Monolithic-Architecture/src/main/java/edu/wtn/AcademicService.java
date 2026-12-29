package edu.wtn;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class AcademicService {
    private final EntityManager entities;

    public AcademicService(EntityManager entities) { this.entities = entities; }

    public <T> List<T> all(Class<T> type) {
        var criteria = entities.getCriteriaBuilder().createQuery(type);
        criteria.select(criteria.from(type));
        return entities.createQuery(criteria).getResultList();
    }

    @Transactional
    public <T> T add(T record) {
        entities.persist(record);
        return record;
    }

    @Transactional
    public Marks assess(long studentId, long courseId, int score) {
        if (score < 0 || score > 100) throw new ResponseStatusException(BAD_REQUEST, "Score must be 0–100");
        var student = entities.find(Student.class, studentId);
        var course = entities.find(Course.class, courseId);
        if (student == null || course == null) throw new ResponseStatusException(NOT_FOUND, "Student or course was not found");
        var prior = entities.createQuery("select m from Marks m where m.student = :student and m.course = :course", Marks.class)
            .setParameter("student", student).setParameter("course", course).getResultStream().findFirst();
        var marks = prior.orElseGet(Marks::new);
        marks.student = student;
        marks.course = course;
        marks.score = score;
        if (prior.isEmpty()) entities.persist(marks);
        return marks;
    }
}
