package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "candidate_assessments")
@Data
public class CandidateAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String candidateName;

    private String assessmentType; // e.g., Core Java & SQL Gate, Full-Stack Capstone, Cloud Readiness
    private Double score;
    private Double maxScore = 100.0;
    private Double passPercentage = 70.0;

    // NOT_SCHEDULED, SCHEDULED, PASSED, FAILED, RETAKE_REQUIRED
    private String resultStatus = "SCHEDULED";

    private Boolean retakeEligible = true;
    private Integer retakeCount = 0;

    private LocalDate assessmentDate;
    private String evaluator;

    @Column(length = 1000)
    private String remarks;
}
