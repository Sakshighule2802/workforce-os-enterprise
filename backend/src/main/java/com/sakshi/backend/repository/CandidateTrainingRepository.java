package com.sakshi.backend.repository;

import com.sakshi.backend.model.CandidateTraining;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CandidateTrainingRepository extends JpaRepository<CandidateTraining, Long> {
    List<CandidateTraining> findByCandidateIdOrderByIdDesc(Long candidateId);
    List<CandidateTraining> findByBatchId(Long batchId);
}
