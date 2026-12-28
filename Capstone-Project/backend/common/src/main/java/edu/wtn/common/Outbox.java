package edu.wtn.common;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wtn.common.Contracts.Event;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.support.TransactionTemplate;

public class Outbox {
    private static final List<String> TOPICS = List.of("student-events","enrollment-events","attendance-events","result-events");
    private final OutboxRepository repository;
    private final KafkaTemplate<String,String> kafka;
    private final ObjectMapper json;
    private final TransactionTemplate transactions;

    public Outbox(OutboxRepository repository,KafkaTemplate<String,String> kafka,ObjectMapper json,TransactionTemplate transactions) {
        this.repository=repository;this.kafka=kafka;this.json=json;this.transactions=transactions;
    }

    @Bean
    NewTopics portalTopics() {
        return new NewTopics(TOPICS.stream().flatMap(topic -> java.util.stream.Stream.of(topic,topic+".DLT"))
            .map(topic -> TopicBuilder.name(topic).partitions(1).replicas(1).build()).toArray(NewTopic[]::new));
    }

    public void enqueue(String topic,String type,String email,long studentId,long courseId,String message) {
        var row=new OutboxMessage();
        row.id=UUID.randomUUID().toString();
        row.topic=topic;
        row.eventKey=email;
        try { row.payload=json.writeValueAsString(new Event(row.id,type,email,studentId,courseId,message)); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Could not serialize portal event",e); }
        row.nextAttempt=Instant.now();
        repository.save(row);
    }

    @Scheduled(fixedDelay=1500)
    public void dispatch() {
        for (var candidate:repository.findTop20ByNextAttemptLessThanEqualOrderByNextAttemptAsc(Instant.now())) {
            if (Thread.currentThread().isInterrupted()) break;
            transactions.executeWithoutResult(status -> repository.lock(candidate.id).ifPresent(this::send));
        }
    }

    private void send(OutboxMessage row) {
        if (row.nextAttempt.isAfter(Instant.now())) return;
        try {
            kafka.send(row.topic,row.eventKey,row.payload).get(8,TimeUnit.SECONDS);
            repository.delete(row);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException | org.apache.kafka.common.KafkaException | org.springframework.kafka.KafkaException e) {
            row.attempts++;
            row.nextAttempt=Instant.now().plusSeconds(Math.min(120,1L<<Math.min(row.attempts,7)));
            LoggerFactory.getLogger(Outbox.class).warn("Kafka event {} deferred (attempt {})",row.id,row.attempts);
        }
    }
}
