package com.sakshi.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidates")
@Data
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String candidateCode; // e.g., WOS-2026-1001

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    @Column(unique = true)
    private String email;

    private String contactNumber;

    @NotBlank(message = "Hiring role is required")
    private String hiringRole; // e.g., Java Full Stack Engineer, Cloud DevOps Analyst

    @NotBlank(message = "Technology category is required")
    private String technologyCategory; // e.g., Java & Spring Boot, Angular & UI, Cloud & AWS

    private String hiringBatch; // e.g., Q1-2026-Lateral, Campus-Wave-2

    // Master Operational Lifecycle Stage
    // REGISTERED -> SCREENING -> HIRING_CONFIRMED -> TRAINING_ASSIGNED -> TRAINING_IN_PROGRESS
    // -> ASSESSMENT_SCHEDULED -> ASSESSMENT_PASSED / ASSESSMENT_FAILED / RETAKE_REQUIRED
    // -> READINESS_REVIEW -> DEPLOYMENT_PENDING -> DEPLOYED
    // Exception States: ON_HOLD, WITHDRAWN, REJECTED, TRAINING_DROPPED, DEPLOYMENT_DELAYED
    private String lifecycleStage = "REGISTERED";

    // Granular Module Statuses
    private String recruitmentStatus = "REGISTERED";     // REGISTERED, SCREENING, INTERVIEW_SCHEDULED, SELECTED, OFFER_PENDING, OFFER_ACCEPTED, REJECTED, WITHDRAWN
    private String trainingStatus = "NOT_ASSIGNED";      // NOT_ASSIGNED, ASSIGNED, IN_PROGRESS, COMPLETED, BEHIND_SCHEDULE, DROPPED
    private String assessmentStatus = "NOT_SCHEDULED"; // NOT_SCHEDULED, SCHEDULED, COMPLETED, PASSED, FAILED, RETAKE_REQUIRED
    private String readinessStatus = "NOT_READY";        // NOT_READY, UNDER_REVIEW, READY_FOR_DEPLOYMENT, ON_HOLD
    private String deploymentStatus = "NOT_INITIATED";   // NOT_INITIATED, AWAITING_APPROVAL, AWAITING_ALLOCATION, DEPLOYMENT_DELAYED, DEPLOYED

    // Key Operational Dates
    private LocalDate joiningDate;
    private LocalDate trainingStartDate;
    private LocalDate trainingEndDate;
    private LocalDate assessmentDate;
    private LocalDate deploymentDate;

    // Ownership & Batch Assignment
    private Long assignedBatchId;
    private String assignedBatchName;
    private String assignedRecruiter;
    private String assignedOperationsCoordinator;

    @Column(length = 1000)
    private String remarks;

    private LocalDateTime createdDate = LocalDateTime.now();
    private LocalDateTime lastUpdatedDate = LocalDateTime.now();

    @PreUpdate
    public void onUpdate() {
        this.lastUpdatedDate = LocalDateTime.now();
    }
}
