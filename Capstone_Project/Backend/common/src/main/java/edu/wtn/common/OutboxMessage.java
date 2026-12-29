package edu.wtn.common;


import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(indexes=@Index(columnList="nextAttempt"))
public class OutboxMessage {
    @Id String id;
    @Column(nullable=false,length=80) String topic;
    @Column(nullable=false,length=254) String eventKey;
    @Column(nullable=false,length=4000) String payload;
    @Column(nullable=false) Instant nextAttempt;
    int attempts;
}
