package edu.wtn.auth;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
public interface AccountRepository extends JpaRepository<Account,String> {
    Optional<Account> findByGoogleSubject(String subject);

    @Transactional
    @Modifying
    @Query("update Account a set a.googleSubject = :subject where a.email = :email and a.googleSubject is null and a.active = true")
    int linkGoogle(@Param("email") String email,@Param("subject") String subject);
}
