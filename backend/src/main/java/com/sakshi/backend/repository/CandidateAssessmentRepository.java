package com.sakshi.backend.repository;

import com.sakshi.backend.model.CandidateAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CandidateAssessmentRepository extends JpaRepository<CandidateAssessment, Long> {
    List<CandidateAssessment> findByCandidateIdOrderByIdDesc(Long candidateId);
}
