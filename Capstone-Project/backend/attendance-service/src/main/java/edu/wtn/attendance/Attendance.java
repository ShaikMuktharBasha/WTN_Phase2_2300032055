package edu.wtn.attendance;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="attendance",uniqueConstraints=@UniqueConstraint(columnNames={"studentId","courseId","sessionDate"}),
    indexes={@Index(columnList="courseId,sessionDate"),@Index(columnList="studentId,courseId")})
public class Attendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public long studentId;
    public long courseId;
    @Column(nullable=false,length=20) public String courseCode;
    @Column(nullable=false) public LocalDate sessionDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) public Status status;

    public enum Status { PRESENT,ABSENT,LATE }
}
