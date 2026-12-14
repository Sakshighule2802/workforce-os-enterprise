package com.sakshi.backend.controller;

import com.sakshi.backend.model.*;
import com.sakshi.backend.repository.*;
import com.sakshi.backend.service.MisDashboardService;
import com.sakshi.backend.service.WorkforceOperationsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ops")
public class OperationsController {

    private final WorkforceOperationsService opsService;
    private final MisDashboardService misService;
    private final CandidateRepository candidateRepo;
    private final TrainingBatchRepository batchRepo;
    private final CandidateTrainingRepository trainingRepo;
    private final CandidateAssessmentRepository assessmentRepo;
    private final DeploymentRecordRepository deploymentRepo;
    private final CandidateNoteRepository noteRepo;
    private final AuditLogRepository auditRepo;

    public OperationsController(
            WorkforceOperationsService opsService,
            MisDashboardService misService,
            CandidateRepository candidateRepo,
            TrainingBatchRepository batchRepo,
            CandidateTrainingRepository trainingRepo,
            CandidateAssessmentRepository assessmentRepo,
            DeploymentRecordRepository deploymentRepo,
            CandidateNoteRepository noteRepo,
            AuditLogRepository auditRepo) {
        this.opsService = opsService;
        this.misService = misService;
        this.candidateRepo = candidateRepo;
        this.batchRepo = batchRepo;
        this.trainingRepo = trainingRepo;
        this.assessmentRepo = assessmentRepo;
        this.deploymentRepo = deploymentRepo;
        this.noteRepo = noteRepo;
        this.auditRepo = auditRepo;
    }

    // ================= MIS & READ ENDPOINTS (ALL AUTHENTICATED ROLES) =================
    @GetMapping("/mis")
    public Map<String, Object> getMisReport() {
        return misService.getFullOperationalMis();
    }

    @GetMapping("/candidates")
    public List<Candidate> getAllCandidates() {
        return candidateRepo.findAll();
    }

    @GetMapping("/candidates/{id}/dossier")
    public Map<String, Object> getCandidateFullDossier(@PathVariable Long id) {
        Candidate candidate = candidateRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));
        return Map.of(
                "candidate", candidate,
                "trainings", trainingRepo.findByCandidateIdOrderByIdDesc(id),
                "assessments", assessmentRepo.findByCandidateIdOrderByIdDesc(id),
                "deployment", deploymentRepo.findByCandidateId(id).orElse(new DeploymentRecord()),
                "notes", noteRepo.findByCandidateIdOrderByCreatedAtDesc(id),
                "history", auditRepo.findByCandidateIdOrderByTimestampDesc(id)
        );
    }

    @GetMapping("/batches")
    public List<TrainingBatch> getAllBatches() {
        return batchRepo.findAll();
    }

    @GetMapping("/trainings")
    public List<CandidateTraining> getAllTrainings() {
        return trainingRepo.findAll();
    }

    @GetMapping("/assessments")
    public List<CandidateAssessment> getAllAssessments() {
        return assessmentRepo.findAll();
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> getGlobalAuditLogs() {
        return auditRepo.findTop30ByOrderByTimestampDesc();
    }

    // ================= 1. HIRING & RECRUITMENT ENDPOINTS =================
    @PostMapping("/candidates")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_RECRUITMENT', 'OPERATIONS')")
    public Candidate registerCandidate(@RequestBody Candidate candidate, Authentication auth) {
        return opsService.registerCandidate(candidate, auth.getName());
    }

    @PutMapping("/candidates/{id}/recruitment")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_RECRUITMENT', 'OPERATIONS')")
    public Candidate updateRecruitment(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        return opsService.updateRecruitmentStatus(
                id, body.get("status"), body.getOrDefault("reason", "Recruitment update"), auth.getName());
    }

    // ================= 2. TRAINING ENDPOINTS =================
    @PostMapping("/batches")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINING_COORDINATOR', 'OPERATIONS')")
    public TrainingBatch createBatch(@RequestBody TrainingBatch batch, Authentication auth) {
        return opsService.createTrainingBatch(batch, auth.getName());
    }

    @PostMapping("/candidates/{id}/assign-batch/{batchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINING_COORDINATOR', 'OPERATIONS')")
    public CandidateTraining assignBatch(@PathVariable Long id, @PathVariable Long batchId, Authentication auth) {
        return opsService.assignCandidateToBatch(id, batchId, auth.getName());
    }

    @PutMapping("/trainings/{trainingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINING_COORDINATOR', 'OPERATIONS')")
    public CandidateTraining updateTraining(@PathVariable Long trainingId, @RequestBody Map<String, Object> body, Authentication auth) {
        Double attendance = Double.valueOf(body.get("attendancePercentage").toString());
        Integer completion = Integer.valueOf(body.get("completionPercentage").toString());
        String status = body.get("status").toString();
        String remarks = body.getOrDefault("trainerRemarks", "").toString();
        return opsService.updateTrainingProgress(trainingId, attendance, completion, status, remarks, auth.getName());
    }

    // ================= 3. ASSESSMENT ENDPOINTS =================
    @PostMapping("/assessments/schedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSESSMENT_COORDINATOR', 'OPERATIONS')")
    public CandidateAssessment scheduleAssessment(@RequestBody CandidateAssessment req, Authentication auth) {
        return opsService.scheduleAssessment(req, auth.getName());
    }

    @PutMapping("/assessments/{assessmentId}/evaluate")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSESSMENT_COORDINATOR', 'OPERATIONS')")
    public CandidateAssessment evaluateAssessment(@PathVariable Long assessmentId, @RequestBody Map<String, Object> body, Authentication auth) {
        Double score = Double.valueOf(body.get("score").toString());
        Double maxScore = Double.valueOf(body.getOrDefault("maxScore", 100.0).toString());
        Double passPct = Double.valueOf(body.getOrDefault("passPercentage", 70.0).toString());
        String evaluator = body.getOrDefault("evaluator", auth.getName()).toString();
        String remarks = body.getOrDefault("remarks", "").toString();
        return opsService.recordAssessmentScore(assessmentId, score, maxScore, passPct, evaluator, remarks, auth.getName());
    }

    // ================= 4. DEPLOYMENT READINESS & EXECUTION =================
    @PutMapping("/candidates/{id}/readiness")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATIONS', 'DEPLOYMENT_MANAGER')")
    public DeploymentRecord verifyReadiness(@PathVariable Long id, @RequestBody Map<String, Boolean> body, Authentication auth) {
        return opsService.verifyReadinessAndApprove(
                id,
                Boolean.TRUE.equals(body.get("documentationVerified")),
                Boolean.TRUE.equals(body.get("operationalApproved")),
                auth.getName()
        );
    }

    @PostMapping("/candidates/{id}/deploy")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEPLOYMENT_MANAGER')")
    public DeploymentRecord deployCandidate(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        return opsService.executeDeployment(
                id,
                body.get("allocatedProject"),
                body.get("businessUnit"),
                body.get("deploymentRole"),
                auth.getName()
        );
    }

    // ================= 5. EXCEPTION STATES & NOTES =================
    @PutMapping("/candidates/{id}/exception")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATIONS', 'HR_RECRUITMENT', 'DEPLOYMENT_MANAGER')")
    public Candidate setException(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        return opsService.setOperationalHoldOrDelay(id, body.get("stage"), body.get("reason"), auth.getName());
    }

    @PostMapping("/candidates/{id}/notes")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_RECRUITMENT', 'TRAINING_COORDINATOR', 'ASSESSMENT_COORDINATOR', 'OPERATIONS', 'DEPLOYMENT_MANAGER')")
    public CandidateNote addNote(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return opsService.addOperationalNote(id, body.get("category"), body.get("content"), auth.getName(), role);
    }
}
