package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "deployment_records")
@Data
public class DeploymentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String candidateName;

    // Readiness Checklist Verification
    private Boolean hiringConfirmed = false;
    private Boolean trainingCompleted = false;
    private Boolean assessmentPassed = false;
    private Boolean documentationVerified = false;
    private Boolean operationalApproved = false;

    // READY_FOR_DEPLOYMENT, AWAITING_APPROVAL, AWAITING_ALLOCATION, DEPLOYMENT_DELAYED, DEPLOYED
    private String deploymentStatus = "AWAITING_APPROVAL";

    private String allocatedProject;
    private String businessUnit;
    private String deploymentRole;
    private LocalDate deploymentDate;

    private String approvedBy;

    @Column(length = 1000)
    private String delayReason;
}
