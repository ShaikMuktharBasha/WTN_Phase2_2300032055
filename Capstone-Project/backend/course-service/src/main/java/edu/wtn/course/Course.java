package edu.wtn.course;


import jakarta.persistence.*;

@Entity
@Table(name="courses",indexes={@Index(columnList="department_id,semester"),@Index(columnList="facultyId")})
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=20) public String code;
    @Column(nullable=false,length=100) public String name;
    @ManyToOne(optional=false) @JoinColumn(name="department_id") public Department department;
    public int semester;
    public int credits;
    public int capacity;
    public Long facultyId;
    public boolean available;
}
