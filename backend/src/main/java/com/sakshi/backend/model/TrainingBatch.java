package com.sakshi.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "training_batches")
@Data
public class TrainingBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Batch name is required")
    @Column(unique = true)
    private String batchName; // e.g., JAVA-FSD-BATCH-04

    @NotBlank(message = "Technology track is required")
    private String technology; // e.g., Java 17 & Spring Boot

    @NotBlank(message = "Trainer name is required")
    private String trainer;

    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private LocalDate actualEndDate;

    // PLANNED, ACTIVE, COMPLETED, DELAYED
    private String batchStatus = "PLANNED";
}
