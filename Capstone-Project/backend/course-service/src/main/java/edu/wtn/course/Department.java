package edu.wtn.course;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name="departments")
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=16) public String code;
    @Column(nullable=false,unique=true,length=100) public String name;
    @OneToMany(mappedBy="department") @JsonIgnore
    public List<Course> courses=new ArrayList<>();
}
