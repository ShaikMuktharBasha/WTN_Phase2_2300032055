package edu.wtn.faculty;


import jakarta.persistence.*;

@Entity
@Table(name="faculty",indexes=@Index(columnList="departmentId"))
public class Faculty {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=254) public String email;
    @Column(nullable=false,length=100) public String name;
    @Column(nullable=false,length=100) public String designation;
    public long departmentId;
}
