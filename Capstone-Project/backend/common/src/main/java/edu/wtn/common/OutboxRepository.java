package edu.wtn.common;


import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OutboxRepository extends JpaRepository<OutboxMessage,String> {
    List<OutboxMessage> findTop20ByNextAttemptLessThanEqualOrderByNextAttemptAsc(Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from OutboxMessage m where m.id=:id")
    Optional<OutboxMessage> lock(@Param("id") String id);
}
