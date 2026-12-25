package edu.wtn;

import jakarta.persistence.*;

@Entity
public class Registration {
    @Id
    public String eventId;
    public long studentId;
}
