package edu.wtn.result;


import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="examination_results",
    uniqueConstraints=@UniqueConstraint(columnNames={"studentId","courseId","semester"}),
    indexes={@Index(columnList="studentId,published,semester"),@Index(columnList="departmentId,published")})
public class ExamResult {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public long studentId;
    public long courseId;
    public long departmentId;
    @Column(nullable=false,length=20) public String courseCode;
    @Column(nullable=false,length=100) public String courseName;
    public int semester;
    public int credits;
    public int internalMarks;
    public int externalMarks;
    public int total;
    public double percentage;
    @Column(nullable=false,length=12) public String grade;
    public int points;
    public boolean passed;
    public boolean published;
    public Instant publishedAt;
}
