package com.sakshi.backend.controller;

import com.sakshi.backend.model.AuditLog;
import com.sakshi.backend.model.Candidate;
import com.sakshi.backend.model.CandidateNote;
import com.sakshi.backend.repository.AuditLogRepository;
import com.sakshi.backend.repository.CandidateNoteRepository;
import com.sakshi.backend.repository.CandidateRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateRepository repository;
    private final AuditLogRepository auditRepo;
    private final CandidateNoteRepository noteRepo;

    public CandidateController(CandidateRepository repository, AuditLogRepository auditRepo, CandidateNoteRepository noteRepo) {
        this.repository = repository;
        this.auditRepo = auditRepo;
        this.noteRepo = noteRepo;
    }

    @GetMapping
    public List<Candidate> getAllCandidates() {
        return repository.findAll();
    }

    @PostMapping
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        candidate.setUpdatedDate(LocalDate.now());
        if (candidate.getOnboardingProgress() == null) {
            candidate.setOnboardingProgress(calculateDefaultProgress(candidate.getStatus()));
        }
        Candidate saved = repository.save(candidate);
        auditRepo.save(new AuditLog("RESOURCE_ONBOARDED", "Created profile for " + saved.getFullName() + " (" + saved.getRole() + ")"));
        return saved;
    }

    // Full Profile Update (Edit any field: salary, skills, manager, experience, progress, etc.)
    @PutMapping("/{id}")
    public Candidate updateFullProfile(@PathVariable Long id, @RequestBody Candidate updated) {
        Candidate existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        existing.setFullName(updated.getFullName());
        existing.setEmail(updated.getEmail());
        existing.setRole(updated.getRole());
        existing.setDepartment(updated.getDepartment());
        existing.setProjectName(updated.getProjectName());
        existing.setStatus(updated.getStatus());
        existing.setSeniorityLevel(updated.getSeniorityLevel());
        existing.setReportingManager(updated.getReportingManager());
        existing.setExperienceYears(updated.getExperienceYears());
        existing.setCurrentCtc(updated.getCurrentCtc());
        existing.setExpectedCtc(updated.getExpectedCtc());
        existing.setPreviousCompany(updated.getPreviousCompany());
        existing.setPreviousRole(updated.getPreviousRole());
        existing.setSkills(updated.getSkills());
        existing.setCertifications(updated.getCertifications());
        existing.setAchievements(updated.getAchievements());
        existing.setOnboardingProgress(updated.getOnboardingProgress());
        existing.setUpdatedDate(LocalDate.now());

        Candidate saved = repository.save(existing);
        auditRepo.save(new AuditLog("PROFILE_UPDATED", "Updated dossier for " + saved.getFullName()));
        return saved;
    }

    @PutMapping("/{id}/status")
    public Candidate updateStatus(@PathVariable Long id, @RequestParam String status) {
        Candidate candidate = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));
        String oldStatus = candidate.getStatus();
        candidate.setStatus(status);
        candidate.setOnboardingProgress(calculateDefaultProgress(status));
        candidate.setUpdatedDate(LocalDate.now());
        Candidate updated = repository.save(candidate);
        auditRepo.save(new AuditLog("STAGE_CHANGED", candidate.getFullName() + ": " + oldStatus + " -> " + status));
        return updated;
    }

    @DeleteMapping("/{id}")
    public void deleteCandidate(@PathVariable Long id) {
        repository.findById(id).ifPresent(c -> {
            repository.deleteById(id);
            auditRepo.save(new AuditLog("RESOURCE_REMOVED", "Removed " + c.getFullName()));
        });
    }

    // HR & Manager Notes Endpoints
    @GetMapping("/{id}/notes")
    public List<CandidateNote> getNotes(@PathVariable Long id) {
        return noteRepo.findByCandidateIdOrderByCreatedAtDesc(id);
    }

    @PostMapping("/{id}/notes")
    public CandidateNote addNote(@PathVariable Long id, @RequestBody CandidateNote note) {
        note.setCandidateId(id);
        CandidateNote saved = noteRepo.save(note);
        auditRepo.save(new AuditLog("REVIEW_NOTE_ADDED", "Added " + note.getNoteType() + " note for resource #" + id));
        return saved;
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> getAuditLogs() {
        return auditRepo.findTop20ByOrderByTimestampDesc();
    }

    private int calculateDefaultProgress(String status) {
        if ("DEPLOYED".equals(status)) return 100;
        if ("BGV_PENDING".equals(status)) return 75;
        if ("OFFER_SENT".equals(status)) return 50;
        return 25;
    }
}
