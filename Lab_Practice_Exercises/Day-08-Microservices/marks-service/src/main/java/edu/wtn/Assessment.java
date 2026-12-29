package edu.wtn;

import jakarta.persistence.*;

@Entity
public class Assessment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public long studentId;
    public long courseId;
    public int score;
}
