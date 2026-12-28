package edu.wtn.student;


import jakarta.persistence.*;

@Entity
@Table(name="students",indexes=@Index(columnList="departmentId,studentName"))
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,length=100) public String studentName;
    @Column(nullable=false,unique=true,length=24) public String rollNumber;
    @Column(nullable=false,unique=true,length=254) public String email;
    @Column(nullable=false,length=32) public String gender;
    @Column(nullable=false) public long departmentId;
    @Column(nullable=false) public int semester;
    @Column(length=25) public String phone;
    @com.fasterxml.jackson.annotation.JsonIgnore
    boolean portalRegistration;
    @OneToOne(cascade=CascadeType.ALL,orphanRemoval=true)
    public Address address;
}
