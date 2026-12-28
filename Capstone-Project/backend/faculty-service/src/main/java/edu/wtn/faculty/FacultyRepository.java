package edu.wtn.faculty;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FacultyRepository extends JpaRepository<Faculty,Long> {
    Optional<Faculty> findByEmail(String email);
}
