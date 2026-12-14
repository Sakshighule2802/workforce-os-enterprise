package com.sakshi.backend.repository;

import com.sakshi.backend.model.DeploymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeploymentRecordRepository extends JpaRepository<DeploymentRecord, Long> {
    Optional<DeploymentRecord> findByCandidateId(Long candidateId);
}
