package edu.wtn.attendance;


import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance,Long> {
    boolean existsByStudentIdAndCourseIdAndSessionDate(long student,long course,LocalDate date);
    List<Attendance> findByStudentIdOrderBySessionDateDesc(long student);
    List<Attendance> findByStudentIdAndCourseId(long student,long course);
    List<Attendance> findByCourseIdOrderBySessionDateDesc(long course);
    List<Attendance> findByCourseIdAndSessionDateOrderByStudentId(long course,LocalDate date);
}
