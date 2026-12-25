package edu.wtn;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"}))
public class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    public Student student;

    @ManyToOne(optional = false) @JoinColumn(name = "course_id")
    public Course course;

    public int score;
}
