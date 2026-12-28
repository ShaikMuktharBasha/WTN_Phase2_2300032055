package edu.wtn.student;


import jakarta.persistence.*;

@Entity
@Table(name="addresses")
public class Address {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,length=255) public String line;
}
