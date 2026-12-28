package edu.wtn.course;


import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface CourseRepository extends JpaRepository<Course,Long> {
    List<Course> findByFacultyId(long id);
    boolean existsByDepartmentId(long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Course c where c.id=:id")
    Optional<Course> lock(@Param("id") long id);
}
