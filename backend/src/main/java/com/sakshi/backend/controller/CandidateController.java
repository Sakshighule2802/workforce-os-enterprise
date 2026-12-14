package com.sakshi.backend.controller;

import com.sakshi.backend.model.AuditLog;
import com.sakshi.backend.model.Candidate;
import com.sakshi.backend.repository.AuditLogRepository;
import com.sakshi.backend.repository.CandidateRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateRepository repository;
    private final AuditLogRepository auditRepo;

    public CandidateController(CandidateRepository repository, AuditLogRepository auditRepo) {
        this.repository = repository;
        this.auditRepo = auditRepo;
    }

    @GetMapping
    public List<Candidate> getAllCandidates() {
        return repository.findAll();
    }

    @PostMapping
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        candidate.setUpdatedDate(LocalDate.now());
        Candidate saved = repository.save(candidate);
        auditRepo.save(new AuditLog("RESOURCE_ADDED", "Added " + saved.getFullName() + " (" + saved.getRole() + ")"));
        return saved;
    }

    @PutMapping("/{id}/status")
    public Candidate updateStatus(@PathVariable Long id, @RequestParam String status) {
        Candidate candidate = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));
        String oldStatus = candidate.getStatus();
        candidate.setStatus(status);
        candidate.setUpdatedDate(LocalDate.now());
        Candidate updated = repository.save(candidate);
        auditRepo.save(new AuditLog("STATUS_CHANGED", candidate.getFullName() + ": " + oldStatus + " -> " + status));
        return updated;
    }

    @DeleteMapping("/{id}")
    public void deleteCandidate(@PathVariable Long id) {
        repository.findById(id).ifPresent(c -> {
            repository.deleteById(id);
            auditRepo.save(new AuditLog("RESOURCE_REMOVED", "Removed " + c.getFullName()));
        });
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> getAuditLogs() {
        return auditRepo.findTop20ByOrderByTimestampDesc();
    }

    // Populates realistic enterprise data for recruiters testing the live demo
    @PostMapping("/seed-demo")
    public List<Candidate> seedDemoData() {
        List<Candidate> demoList = List.of(
            create("Aarav Kulkarni", "aarav.k@enterprise.com", "Senior Java Spring Boot Dev", "HSBC Core Banking", "DEPLOYED"),
            create("Sneha Deshmukh", "sneha.d@enterprise.com", "Angular UI Architect", "HSBC Core Banking", "DEPLOYED"),
            create("Rohan Mehta", "rohan.m@enterprise.com", "Cloud DevOps Engineer", "AWS Migration Phase 2", "BGV_PENDING"),
            create("Ananya Iyer", "ananya.i@enterprise.com", "PMO Governance Lead", "Global Workforce Ops", "DEPLOYED"),
            create("Vikram Joshi", "vikram.j@enterprise.com", "Full Stack Java + Angular", "Barclays Payment Gateway", "OFFER_SENT"),
            create("Pooja Nair", "pooja.n@enterprise.com", "Data & SQL Analyst", "AWS Migration Phase 2", "BGV_PENDING"),
            create("Siddharth Rao", "sid.r@enterprise.com", "Backend Microservices Dev", "Barclays Payment Gateway", "INTERVIEW"),
            create("Meera Krishnan", "meera.k@enterprise.com", "QA Automation (JUnit/Selenium)", "HSBC Core Banking", "DEPLOYED")
        );
        List<Candidate> saved = repository.saveAll(demoList);
        auditRepo.save(new AuditLog("DEMO_SEEDED", "Populated 8 enterprise sample resources"));
        return saved;
    }

    private Candidate create(String name, String email, String role, String project, String status) {
        Candidate c = new Candidate();
        c.setFullName(name);
        c.setEmail(email);
        c.setRole(role);
        c.setProjectName(project);
        c.setStatus(status);
        c.setUpdatedDate(LocalDate.now());
        return c;
    }
}
