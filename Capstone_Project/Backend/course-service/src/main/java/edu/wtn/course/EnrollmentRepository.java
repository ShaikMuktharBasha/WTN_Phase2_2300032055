package edu.wtn.course;


import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    Optional<Enrollment> findByStudentIdAndCourseId(long studentId,long courseId);
    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(long studentId);
    List<Enrollment> findByCourseIdAndActiveTrue(long courseId);
    long countByCourseIdAndActiveTrue(long courseId);
    boolean existsByCourseId(long courseId);
}
