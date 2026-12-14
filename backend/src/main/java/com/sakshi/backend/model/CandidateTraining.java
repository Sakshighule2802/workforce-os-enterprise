package com.sakshi.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "candidate_trainings")
@Data
public class CandidateTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String candidateName;
    private Long batchId;
    private String batchName;
    private String technology;

    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private LocalDate actualCompletionDate;

    private Double attendancePercentage = 0.0;
    private Integer completionPercentage = 0; // 0 to 100

    // ASSIGNED, IN_PROGRESS, BEHIND_SCHEDULE, COMPLETED, DROPPED
    private String status = "ASSIGNED";

    @Column(length = 1000)
    private String trainerRemarks;
}
