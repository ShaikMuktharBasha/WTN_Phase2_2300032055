package edu.wtn.result;


import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification,String> {
    List<Notification> findTop100ByEmailOrderByCreatedAtDesc(String email);
    Optional<Notification> findByIdAndEmail(String id,String email);
}
