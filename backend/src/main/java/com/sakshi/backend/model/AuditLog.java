package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String entityType; // CANDIDATE, TRAINING, ASSESSMENT, DEPLOYMENT, AUTH
    private String action;
    private String performedBy;

    @Column(length = 1500)
    private String details;

    private String reason;
    private LocalDateTime timestamp = LocalDateTime.now();

    public AuditLog(Long candidateId, String entityType, String action, String performedBy, String details, String reason) {
        this.candidateId = candidateId;
        this.entityType = entityType;
        this.action = action;
        this.performedBy = performedBy;
        this.details = details;
        this.reason = reason;
        this.timestamp = LocalDateTime.now();
    }
}
