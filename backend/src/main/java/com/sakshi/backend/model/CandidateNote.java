package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidate_notes")
@Data
public class CandidateNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String author;
    private String authorRole;

    // HR_REVIEW, TRAINING_UPDATE, ASSESSMENT_REVIEW, DEPLOYMENT_UPDATE, OPERATIONAL_ISSUE
    private String category;

    @Column(length = 1500)
    private String content;

    private LocalDateTime createdAt = LocalDateTime.now();
}
