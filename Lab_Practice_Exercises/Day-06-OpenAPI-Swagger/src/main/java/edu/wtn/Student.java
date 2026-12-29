package edu.wtn;

import jakarta.persistence.*;

@Entity
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long studentId;
    public String studentName;
    public String department;
    @Column(unique = true, nullable = false)
    public String email;
    public int marks;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    public Address address;

    @ManyToOne
    public Department departmentRecord;

    @ManyToMany(fetch = FetchType.EAGER)
    public java.util.Set<Course> courses = new java.util.LinkedHashSet<>();

}
