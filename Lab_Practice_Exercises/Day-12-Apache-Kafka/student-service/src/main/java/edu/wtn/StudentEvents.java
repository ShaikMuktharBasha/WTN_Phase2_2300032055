package edu.wtn;

import java.util.UUID;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class StudentEvents {
    private final KafkaTemplate<String, String> kafka;
    public StudentEvents(KafkaTemplate<String, String> kafka) { this.kafka = kafka; }

    @Bean
    NewTopic studentEventsTopic() { return TopicBuilder.name("student-events").partitions(1).replicas(1).build(); }

    public void registered(long studentId) {
        try {
            kafka.send("student-events", Long.toString(studentId), UUID.randomUUID() + ":" + studentId)
                .get(5, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Registration event interrupted", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Registration event unavailable", e);
        }
    }
}
