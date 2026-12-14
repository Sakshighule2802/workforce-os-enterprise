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

    private String fullName;
    private String email;
    private String role;          // e.g., Java Developer, PMO Analyst
    private String projectName;   // e.g., BFSI Cloud Migration
    private String status;        // INTERVIEW, OFFER_SENT, BGV_PENDING, DEPLOYED
    private LocalDate updatedDate = LocalDate.now();
}
