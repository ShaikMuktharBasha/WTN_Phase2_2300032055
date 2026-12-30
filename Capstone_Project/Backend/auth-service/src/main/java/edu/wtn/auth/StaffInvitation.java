package edu.wtn.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="staff_invitations")
class StaffInvitation {
    @Id @Column(length=254) String email;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) StaffInvitations.Role role;
    @Column(nullable=false,length=32) byte[] codeHash;
    @Column(nullable=false) Instant expiresAt;
}
