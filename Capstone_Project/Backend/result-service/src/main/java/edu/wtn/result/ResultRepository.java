package edu.wtn.result;


import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ResultRepository extends JpaRepository<ExamResult,Long> {
    List<ExamResult> findByStudentIdAndPublishedTrueOrderBySemesterAscCourseCodeAsc(long studentId);
    List<ExamResult> findByCourseIdOrderByStudentId(long courseId);
    List<ExamResult> findByPublishedTrue();
    Optional<ExamResult> findByStudentIdAndCourseIdAndSemester(long studentId,long courseId,int semester);

    @Query("select r from ExamResult r where r.published=true and r.percentage > :minimum")
    List<ExamResult> findByMarksGreaterThan(@Param("minimum") double minimum);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ExamResult r where r.id=:id")
    Optional<ExamResult> lock(@Param("id") long id);
}
