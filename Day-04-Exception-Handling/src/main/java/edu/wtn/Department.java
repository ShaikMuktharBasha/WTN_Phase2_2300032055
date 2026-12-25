package edu.wtn;

import jakarta.persistence.*;

@Entity
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    @OneToMany(mappedBy = "departmentRecord")
    @com.fasterxml.jackson.annotation.JsonIgnore
    public java.util.List<Student> students = new java.util.ArrayList<>();
}
