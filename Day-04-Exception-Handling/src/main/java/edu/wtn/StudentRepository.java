package edu.wtn;


import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(int marks);

    Page<Student> findByDepartmentIgnoreCase(String department, Pageable pageable);

    @Query("select s from Student s where lower(s.department) = lower(:department) and s.marks >= :minimum order by s.marks desc")
    List<Student> findDepartmentAchievers(@Param("department") String department, @Param("minimum") int minimum);
    boolean existsByEmailIgnoreCaseAndStudentIdNot(String email, Long id);
}
