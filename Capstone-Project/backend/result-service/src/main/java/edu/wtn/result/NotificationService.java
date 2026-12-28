package edu.wtn.result;


import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wtn.common.Contracts.Event;
import edu.wtn.common.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final ObjectMapper json;
    private final EntityManager entities;

    public NotificationService(NotificationRepository notifications,ObjectMapper json,EntityManager entities) {
        this.notifications=notifications;this.json=json;this.entities=entities;
    }

    @KafkaListener(topics={"student-events","enrollment-events","attendance-events","result-events"},groupId="result-notifications")
    @Transactional
    public void receive(String payload) throws com.fasterxml.jackson.core.JsonProcessingException {
        var event=json.readValue(payload,Event.class);
        String id=UUID.fromString(event.id()).toString();
        if(notifications.existsById(id)) return;
        var notification=new Notification();
        notification.id=id;notification.email=event.email();notification.type=event.type();
        notification.message=event.message();notification.createdAt=Instant.now();
        entities.persist(notification);
    }

    List<Notification> personal(String email) { return notifications.findTop100ByEmailOrderByCreatedAtDesc(email); }

    @Transactional
    public void markSeen(String id,String email) {
        var row=notifications.findByIdAndEmail(id,email).orElseThrow(() -> new ResourceNotFoundException("Notification"));
        row.seen=true;
    }
}
