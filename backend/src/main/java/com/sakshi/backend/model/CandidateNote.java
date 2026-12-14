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
    private String noteType; // INTERVIEW_FEEDBACK, HR_REVIEW, BGV_UPDATE, PERFORMANCE
    
    @Column(length = 1000)
    private String content;

    private LocalDateTime createdAt = LocalDateTime.now();
}
