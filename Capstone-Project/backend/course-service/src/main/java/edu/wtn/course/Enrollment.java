package edu.wtn.course;


import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="enrollments",uniqueConstraints=@UniqueConstraint(columnNames={"studentId","course_id"}),
    indexes=@Index(columnList="course_id,active"))
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public long studentId;
    @ManyToOne(optional=false) @JoinColumn(name="course_id") public Course course;
    public boolean active;
    @Column(nullable=false) public Instant enrolledAt;
}
