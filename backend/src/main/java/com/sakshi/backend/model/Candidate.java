package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "candidates")
@Data
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Core Identity & Assignment
    private String fullName;
    private String email;
    private String role;              // e.g., Senior Java Full Stack Engineer
    private String department;        // Engineering, Cloud & DevOps, PMO, QA, Product
    private String projectName;       // e.g., Core Banking Modernization
    private String status;            // INTERVIEW, OFFER_SENT, BGV_PENDING, DEPLOYED

    // Company Hierarchy & Reporting Tree
    private String seniorityLevel;    // JUNIOR, SENIOR, TEAM_LEAD, MANAGER, HR_PARTNER
    private String reportingManager;  // Name of manager/lead they report to

    // Experience, Compensation & Career History
    private Double experienceYears;   // e.g., 4.5
    private String currentCtc;        // e.g., 12.5 LPA
    private String expectedCtc;       // e.g., 15.0 LPA
    private String previousCompany;   // e.g., Infosys / TCS
    private String previousRole;      // e.g., Systems Engineer

    // Skills, Certifications & Achievements
    @Column(length = 1000)
    private String skills;            // Comma-separated: Java, Spring Boot, Angular, AWS
    @Column(length = 1000)
    private String certifications;    // Comma-separated: AWS Certified Developer, Google GenAI
    @Column(length = 1000)
    private String achievements;      // e.g., Star Performer Q3, Cut API latency by 40%

    // Workspace Onboarding Progress (0 - 100%)
    private Integer onboardingProgress = 25;

    private LocalDate updatedDate = LocalDate.now();
}
