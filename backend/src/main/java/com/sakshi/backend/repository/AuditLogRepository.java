package com.sakshi.backend.repository;

import com.sakshi.backend.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop30ByOrderByTimestampDesc();
    List<AuditLog> findByCandidateIdOrderByTimestampDesc(Long candidateId);
}
