package com.sakshi.backend.repository;

import com.sakshi.backend.model.CandidateNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CandidateNoteRepository extends JpaRepository<CandidateNote, Long> {
    List<CandidateNote> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);
}
