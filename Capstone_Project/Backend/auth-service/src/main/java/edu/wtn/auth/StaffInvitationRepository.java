package edu.wtn.auth;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StaffInvitationRepository extends JpaRepository<StaffInvitation,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invite from StaffInvitation invite where invite.email = :email")
    Optional<StaffInvitation> lockByEmail(@Param("email") String email);
}
