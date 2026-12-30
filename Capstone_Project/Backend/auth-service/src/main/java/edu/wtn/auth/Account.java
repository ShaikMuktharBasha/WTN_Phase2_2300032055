package edu.wtn.auth;


import jakarta.persistence.*;

@Entity
@Table(name="users")
public class Account {
    @Id @Column(length=254) String email;
    @Column(nullable=false,length=100) String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) Role role;
    boolean active;
    @Column(unique=true,length=255) String googleSubject;

    enum Role { ADMIN,FACULTY,STUDENT }
}
