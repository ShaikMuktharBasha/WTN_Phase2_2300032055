package edu.wtn.student;


import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student,Long> {
    Optional<Student> findByEmail(String email);
    boolean existsByRollNumberAndIdNot(String rollNumber,long id);
    @Query("select s from Student s where s.departmentId=:departmentId")
    List<Student> findByDepartment(@Param("departmentId") long departmentId);
    List<Student> findByStudentName(String studentName);

    @Query(        """

        select s from Student s where (:department is null or s.departmentId=:department)
        and (lower(s.studentName) like concat('%',:query,'%') or lower(s.rollNumber) like concat('%',:query,'%')
        or lower(s.email) like concat('%',:query,'%'))
        """)
    Page<Student> search(@Param("query") String query,@Param("department") Long department,Pageable pageable);
}
