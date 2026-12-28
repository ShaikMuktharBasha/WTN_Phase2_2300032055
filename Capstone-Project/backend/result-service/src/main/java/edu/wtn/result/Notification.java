package edu.wtn.result;


import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="notifications",indexes=@Index(columnList="email,createdAt"))
public class Notification {
    @Id @Column(length=36) public String id;
    @Column(nullable=false,length=254) public String email;
    @Column(nullable=false,length=40) public String type;
    @Column(nullable=false,length=500) public String message;
    @Column(nullable=false) public Instant createdAt;
    public boolean seen;
}
