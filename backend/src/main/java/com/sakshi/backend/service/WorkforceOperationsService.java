
package com.sakshi.backend.service;

import com.sakshi.backend.model.*;
import com.sakshi.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class WorkforceOperationsService {

        private final CandidateRepository candidateRepo;
        private final TrainingBatchRepository batchRepo;
        private final CandidateTrainingRepository trainingRepo;
        private final CandidateAssessmentRepository assessmentRepo;
        private final DeploymentRecordRepository deploymentRepo;
        private final CandidateNoteRepository noteRepo;
        private final AuditLogRepository auditRepo;

        private static final Set<String> VALID_RECRUITMENT = Set.of(
                        "REGISTERED", "SCREENING", "INTERVIEW_SCHEDULED", "SELECTED",
                        "OFFER_PENDING", "OFFER_ACCEPTED", "REJECTED", "WITHDRAWN");

        public WorkforceOperationsService(
                        CandidateRepository candidateRepo,
                        TrainingBatchRepository batchRepo,
                        CandidateTrainingRepository trainingRepo,
                        CandidateAssessmentRepository assessmentRepo,
                        DeploymentRecordRepository deploymentRepo,
                        CandidateNoteRepository noteRepo,
                        AuditLogRepository auditRepo) {

                this.candidateRepo = candidateRepo;
                this.batchRepo = batchRepo;
                this.trainingRepo = trainingRepo;
                this.assessmentRepo = assessmentRepo;
                this.deploymentRepo = deploymentRepo;
                this.noteRepo = noteRepo;
                this.auditRepo = auditRepo;
        }

        // ================= 1. HIRING & RECRUITMENT =================

        @Transactional
        public Candidate registerCandidate(Candidate c, String actor) {

                if (c.getFullName() == null || c.getFullName().trim().length() < 2) {
                        throw new IllegalArgumentException(
                                        "Full name must be at least 2 characters.");
                }

                if (c.getEmail() == null || !c.getEmail().contains("@")) {
                        throw new IllegalArgumentException(
                                        "Valid email address is required.");
                }

                if (c.getHiringRole() == null || c.getHiringRole().isBlank()) {
                        throw new IllegalArgumentException(
                                        "Hiring role is required.");
                }

                if (c.getTechnologyCategory() == null
                                || c.getTechnologyCategory().isBlank()) {
                        throw new IllegalArgumentException(
                                        "Technology category is required.");
                }

                c.setCandidateCode(
                                "WOS-" + LocalDate.now().getYear()
                                                + "-" + (1000 + (int) (Math.random() * 9000)));

                c.setRecruitmentStatus("REGISTERED");
                c.setLifecycleStage("REGISTERED");
                c.setTrainingStatus("NOT_ASSIGNED");
                c.setAssessmentStatus("NOT_SCHEDULED");
                c.setReadinessStatus("NOT_READY");
                c.setDeploymentStatus("NOT_INITIATED");

                Candidate saved = candidateRepo.save(c);

                auditRepo.save(new AuditLog(
                                saved.getId(),
                                "CANDIDATE",
                                "CANDIDATE_REGISTERED",
                                actor,
                                "Registered " + saved.getFullName()
                                                + " for " + saved.getHiringRole(),
                                "Initial intake"));

                return saved;
        }

        @Transactional
        public Candidate updateRecruitmentStatus(
                        Long candidateId,
                        String newStatus,
                        String reason,
                        String actor) {

                if (!VALID_RECRUITMENT.contains(newStatus)) {
                        throw new IllegalArgumentException(
                                        "Invalid recruitment status: " + newStatus);
                }

                Candidate c = getCandidateOrThrow(candidateId);

                String old = c.getRecruitmentStatus();

                c.setRecruitmentStatus(newStatus);

                if ("REJECTED".equals(newStatus)
                                || "WITHDRAWN".equals(newStatus)) {

                        c.setLifecycleStage(newStatus);

                } else if ("OFFER_ACCEPTED".equals(newStatus)
                                || "SELECTED".equals(newStatus)) {

                        c.setLifecycleStage("HIRING_CONFIRMED");

                        if (c.getJoiningDate() == null) {
                                c.setJoiningDate(LocalDate.now());
                        }

                } else {
                        c.setLifecycleStage("SCREENING");
                }

                Candidate saved = candidateRepo.save(c);

                auditRepo.save(new AuditLog(
                                candidateId,
                                "CANDIDATE",
                                "RECRUITMENT_UPDATED",
                                actor,
                                "Recruitment status: " + old + " -> " + newStatus,
                                reason));

                return saved;
        }

        // ================= 2. TRAINING MANAGEMENT =================

        @Transactional
        public TrainingBatch createTrainingBatch(
                        TrainingBatch batch,
                        String actor) {

                if (batch.getBatchName() == null
                                || batch.getBatchName().isBlank()) {
                        throw new IllegalArgumentException(
                                        "Batch name is required.");
                }

                TrainingBatch saved = batchRepo.save(batch);

                auditRepo.save(new AuditLog(
                                null,
                                "TRAINING",
                                "BATCH_CREATED",
                                actor,
                                "Created batch " + saved.getBatchName()
                                                + " (" + saved.getTechnology() + ")",
                                "Academy planning"));

                return saved;
        }

        @Transactional
        public CandidateTraining assignCandidateToBatch(Long candidateId, Long batchId, String actor) {
                Candidate c = getCandidateOrThrow(candidateId);
                if (!Set.of("SELECTED", "OFFER_ACCEPTED").contains(c.getRecruitmentStatus())) {
                        throw new IllegalArgumentException(
                                        "Cannot assign training: Candidate hiring status must be SELECTED or OFFER_ACCEPTED.");
                }
                // Prevent duplicate active or completed training enrollment
                boolean alreadyInTraining = trainingRepo.findByCandidateIdOrderByIdDesc(candidateId).stream()
                                .anyMatch(t -> Set.of("ASSIGNED", "IN_PROGRESS", "BEHIND_SCHEDULE", "COMPLETED")
                                                .contains(t.getStatus()));
                if (alreadyInTraining) {
                        throw new IllegalArgumentException(
                                        "Candidate is already enrolled in or has completed an active training batch.");
                }

                TrainingBatch batch = batchRepo.findById(batchId)
                                .orElseThrow(() -> new RuntimeException("Training batch not found"));

                CandidateTraining ct = new CandidateTraining();
                ct.setCandidateId(c.getId());
                ct.setCandidateName(c.getFullName());
                ct.setBatchId(batch.getId());
                ct.setBatchName(batch.getBatchName());
                ct.setTechnology(batch.getTechnology());
                ct.setStartDate(batch.getStartDate() != null ? batch.getStartDate() : LocalDate.now());
                ct.setExpectedEndDate(batch.getExpectedEndDate() != null ? batch.getExpectedEndDate()
                                : LocalDate.now().plusDays(30));
                ct.setStatus("IN_PROGRESS");

                c.setAssignedBatchId(batch.getId());
                c.setAssignedBatchName(batch.getBatchName());
                c.setTrainingStartDate(ct.getStartDate());
                c.setTrainingEndDate(ct.getExpectedEndDate());
                c.setTrainingStatus("IN_PROGRESS");
                c.setLifecycleStage("TRAINING_IN_PROGRESS");
                candidateRepo.save(c);

                CandidateTraining saved = trainingRepo.save(ct);
                auditRepo.save(new AuditLog(candidateId, "TRAINING", "TRAINING_ASSIGNED", actor,
                                "Assigned to batch " + batch.getBatchName(), "Cohort allocation"));
                return saved;
        }

        @Transactional
        public CandidateTraining updateTrainingProgress(
                        Long trainingId,
                        Double attendance,
                        Integer completion,
                        String status,
                        String remarks,
                        String actor) {

                CandidateTraining ct = trainingRepo.findById(trainingId)
                                .orElseThrow(() -> new RuntimeException("Training record not found"));

                Candidate c = getCandidateOrThrow(ct.getCandidateId());

                if (completion < 0 || completion > 100
                                || attendance < 0 || attendance > 100) {

                        throw new IllegalArgumentException(
                                        "Attendance and completion percentages "
                                                        + "must be between 0 and 100.");
                }

                if ("COMPLETED".equals(status)
                                && (completion < 100 || attendance < 75.0)) {

                        throw new IllegalArgumentException(
                                        "Cannot mark Training COMPLETED unless "
                                                        + "completion is 100% and attendance "
                                                        + "is at least 75%.");
                }

                ct.setAttendancePercentage(attendance);
                ct.setCompletionPercentage(completion);
                ct.setStatus(status);
                ct.setTrainerRemarks(remarks);

                if ("COMPLETED".equals(status)) {

                        ct.setActualCompletionDate(LocalDate.now());

                        c.setTrainingEndDate(LocalDate.now());
                        c.setTrainingStatus("COMPLETED");
                        c.setLifecycleStage("ASSESSMENT");

                } else if ("DROPPED".equals(status)) {

                        c.setTrainingStatus("DROPPED");
                        c.setLifecycleStage("TRAINING_DROPPED");

                } else {

                        c.setTrainingStatus(status);
                        c.setLifecycleStage("TRAINING_IN_PROGRESS");
                }

                candidateRepo.save(c);

                CandidateTraining saved = trainingRepo.save(ct);

                auditRepo.save(new AuditLog(
                                c.getId(),
                                "TRAINING",
                                "TRAINING_PROGRESS_UPDATED",
                                actor,
                                "Training " + status
                                                + " (" + completion + "% complete, "
                                                + attendance + "% attendance)",
                                remarks));

                return saved;
        }

        // ================= 3. ASSESSMENT & RETAKE MANAGEMENT =================

        @Transactional
        public CandidateAssessment scheduleAssessment(CandidateAssessment req, String actor) {
                Candidate c = getCandidateOrThrow(req.getCandidateId());
                if (!"COMPLETED".equals(c.getTrainingStatus())) {
                        throw new IllegalArgumentException(
                                        "Cannot schedule assessment: Candidate must complete assigned training first.");
                }

                List<CandidateAssessment> previous = assessmentRepo.findByCandidateIdOrderByIdDesc(c.getId());

                // Block if already PASSED
                boolean alreadyPassed = previous.stream().anyMatch(a -> "PASSED".equals(a.getResultStatus()));
                if (alreadyPassed) {
                        throw new IllegalArgumentException(
                                        "Candidate has already PASSED the gate assessment and cannot be re-scheduled.");
                }

                // Block if an exam is already SCHEDULED and awaiting score
                boolean hasOpenExam = previous.stream().anyMatch(a -> "SCHEDULED".equals(a.getResultStatus()));
                if (hasOpenExam) {
                        throw new IllegalArgumentException(
                                        "Candidate already has a SCHEDULED assessment awaiting evaluation.");
                }

                int failedAttempts = (int) previous.stream()
                                .filter(a -> Set.of("FAILED", "RETAKE_REQUIRED").contains(a.getResultStatus()))
                                .count();
                if (failedAttempts >= 2) {
                        throw new IllegalArgumentException(
                                        "Maximum retake attempts (2) already used for this candidate.");
                }

                req.setCandidateName(c.getFullName());
                req.setRetakeCount(failedAttempts);
                req.setResultStatus("SCHEDULED");
                if (req.getAssessmentDate() == null)
                        req.setAssessmentDate(LocalDate.now());

                c.setAssessmentDate(req.getAssessmentDate());
                c.setAssessmentStatus("SCHEDULED");
                c.setLifecycleStage("ASSESSMENT");
                candidateRepo.save(c);

                CandidateAssessment saved = assessmentRepo.save(req);
                auditRepo.save(new AuditLog(c.getId(), "ASSESSMENT", "ASSESSMENT_SCHEDULED", actor,
                                "Scheduled " + req.getAssessmentType() + " (Attempt #" + (failedAttempts + 1) + ")",
                                "Evaluation gate"));
                return saved;
        }

        @Transactional
        public CandidateAssessment recordAssessmentScore(
                        Long assessmentId,
                        Double score,
                        Double maxScore,
                        Double passPct,
                        String evaluator,
                        String remarks,
                        String actor) {

                CandidateAssessment ca = assessmentRepo.findById(assessmentId)
                                .orElseThrow(() -> new RuntimeException("Assessment record not found"));

                Candidate c = getCandidateOrThrow(ca.getCandidateId());

                if (score == null || maxScore == null
                                || maxScore <= 0 || score < 0 || score > maxScore) {

                        throw new IllegalArgumentException(
                                        "Invalid assessment score values.");
                }

                double achievedPct = (score / maxScore) * 100.0;

                boolean passed = achievedPct >= passPct;

                ca.setScore(score);
                ca.setMaxScore(maxScore);
                ca.setPassPercentage(passPct);
                ca.setEvaluator(evaluator);
                ca.setRemarks(remarks);
                ca.setAssessmentDate(LocalDate.now());

                if (passed) {

                        ca.setResultStatus("PASSED");
                        ca.setRetakeEligible(false);

                        c.setAssessmentStatus("PASSED");
                        c.setReadinessStatus("UNDER_REVIEW");
                        c.setLifecycleStage("DEPLOYMENT_READINESS_REVIEW");

                        initializeDeploymentChecklist(c);

                } else {

                        boolean canRetake = ca.getRetakeCount() < 1;

                        ca.setResultStatus(
                                        canRetake ? "RETAKE_REQUIRED" : "FAILED");

                        ca.setRetakeEligible(canRetake);

                        c.setAssessmentStatus(
                                        canRetake ? "RETAKE_REQUIRED" : "FAILED");

                        c.setLifecycleStage(
                                        canRetake
                                                        ? "RETAKE_REQUIRED"
                                                        : "ASSESSMENT_FAILED");
                }

                candidateRepo.save(c);

                CandidateAssessment saved = assessmentRepo.save(ca);

                auditRepo.save(new AuditLog(
                                c.getId(),
                                "ASSESSMENT",
                                "ASSESSMENT_EVALUATED",
                                actor,
                                String.format(
                                                "Scored %.1f/%.1f (%.1f%%) -> %s",
                                                score,
                                                maxScore,
                                                achievedPct,
                                                ca.getResultStatus()),
                                remarks));

                return saved;
        }

        private void initializeDeploymentChecklist(Candidate c) {

                DeploymentRecord dr = deploymentRepo
                                .findByCandidateId(c.getId())
                                .orElse(new DeploymentRecord());

                dr.setCandidateId(c.getId());
                dr.setCandidateName(c.getFullName());
                dr.setHiringConfirmed(true);
                dr.setTrainingCompleted(true);
                dr.setAssessmentPassed(true);
                dr.setDeploymentStatus("AWAITING_APPROVAL");

                deploymentRepo.save(dr);
        }

        // ================= 4. DEPLOYMENT READINESS & ALLOCATION =================

        @Transactional
        public DeploymentRecord verifyReadinessAndApprove(
                        Long candidateId,
                        boolean docsVerified,
                        boolean opsApproved,
                        String actor) {

                Candidate c = getCandidateOrThrow(candidateId);

                if (!"PASSED".equals(c.getAssessmentStatus())) {
                        throw new IllegalArgumentException(
                                        "Cannot verify deployment readiness: "
                                                        + "Candidate has not passed assessment.");
                }

                DeploymentRecord dr = deploymentRepo
                                .findByCandidateId(candidateId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Deployment readiness record not found"));

                dr.setDocumentationVerified(docsVerified);
                dr.setOperationalApproved(opsApproved);

                if (docsVerified && opsApproved) {

                        dr.setApprovedBy(actor);
                        dr.setDeploymentStatus("READY_FOR_DEPLOYMENT");

                        c.setReadinessStatus("READY_FOR_DEPLOYMENT");
                        c.setDeploymentStatus("AWAITING_ALLOCATION");
                        c.setLifecycleStage("DEPLOYMENT_PENDING");

                } else {

                        dr.setDeploymentStatus("AWAITING_APPROVAL");
                        c.setReadinessStatus("UNDER_REVIEW");
                }

                candidateRepo.save(c);

                DeploymentRecord saved = deploymentRepo.save(dr);

                auditRepo.save(new AuditLog(
                                candidateId,
                                "DEPLOYMENT",
                                "READINESS_VERIFIED",
                                actor,
                                "Docs Verified: " + docsVerified
                                                + ", Ops Approved: " + opsApproved
                                                + " -> " + dr.getDeploymentStatus(),
                                "Readiness gate"));

                return saved;
        }

        @Transactional
        public DeploymentRecord executeDeployment(
                        Long candidateId,
                        String project,
                        String businessUnit,
                        String deploymentRole,
                        String actor) {

                Candidate c = getCandidateOrThrow(candidateId);

                DeploymentRecord dr = deploymentRepo
                                .findByCandidateId(candidateId)
                                .orElseThrow(() -> new RuntimeException("Deployment record not found"));

                if (!Boolean.TRUE.equals(dr.getHiringConfirmed())
                                || !Boolean.TRUE.equals(dr.getTrainingCompleted())
                                || !Boolean.TRUE.equals(dr.getAssessmentPassed())
                                || !Boolean.TRUE.equals(dr.getDocumentationVerified())
                                || !Boolean.TRUE.equals(dr.getOperationalApproved())) {

                        throw new IllegalArgumentException(
                                        "Deployment Blocked: All 5 readiness criteria "
                                                        + "(Hiring, Training, Assessment, Docs, "
                                                        + "Ops Approval) must be satisfied first.");
                }

                if (project == null || project.isBlank()) {
                        throw new IllegalArgumentException(
                                        "Allocated project or business unit is required to deploy.");
                }

                dr.setAllocatedProject(project);
                dr.setBusinessUnit(businessUnit);

                dr.setDeploymentRole(
                                deploymentRole != null && !deploymentRole.isBlank()
                                                ? deploymentRole
                                                : c.getHiringRole());

                dr.setDeploymentDate(LocalDate.now());
                dr.setDeploymentStatus("DEPLOYED");

                c.setDeploymentStatus("DEPLOYED");
                c.setDeploymentDate(LocalDate.now());
                c.setLifecycleStage("DEPLOYED");

                candidateRepo.save(c);

                DeploymentRecord saved = deploymentRepo.save(dr);

                auditRepo.save(new AuditLog(
                                candidateId,
                                "DEPLOYMENT",
                                "CANDIDATE_DEPLOYED",
                                actor,
                                "Deployed to " + project
                                                + " (" + businessUnit + ") as "
                                                + dr.getDeploymentRole(),
                                "Final deployment"));

                return saved;
        }

        @Transactional
        public Candidate setOperationalHoldOrDelay(
                        Long candidateId,
                        String exceptionStage,
                        String reason,
                        String actor) {

                if (reason == null || reason.isBlank()) {
                        throw new IllegalArgumentException(
                                        "A documented operational reason is mandatory "
                                                        + "for placing a candidate On Hold or Delayed.");
                }

                Candidate c = getCandidateOrThrow(candidateId);

                c.setLifecycleStage(exceptionStage);

                if ("ON_HOLD".equals(exceptionStage)) {

                        c.setReadinessStatus("ON_HOLD");

                } else if ("DEPLOYMENT_DELAYED".equals(exceptionStage)) {

                        c.setDeploymentStatus("DEPLOYMENT_DELAYED");

                        deploymentRepo.findByCandidateId(candidateId)
                                        .ifPresent(dr -> {
                                                dr.setDeploymentStatus("DEPLOYMENT_DELAYED");
                                                dr.setDelayReason(reason);
                                                deploymentRepo.save(dr);
                                        });
                }

                Candidate saved = candidateRepo.save(c);

                auditRepo.save(new AuditLog(
                                candidateId,
                                "CANDIDATE",
                                "EXCEPTION_STATE_SET",
                                actor,
                                "Marked as " + exceptionStage,
                                reason));

                return saved;
        }

        @Transactional
        public CandidateNote addOperationalNote(
                        Long candidateId,
                        String category,
                        String content,
                        String actor,
                        String role) {

                getCandidateOrThrow(candidateId);

                if (content == null || content.isBlank()) {
                        throw new IllegalArgumentException(
                                        "Note content cannot be empty.");
                }

                CandidateNote note = new CandidateNote();

                note.setCandidateId(candidateId);
                note.setCategory(category);
                note.setContent(content);
                note.setAuthor(actor);
                note.setAuthorRole(role);

                CandidateNote saved = noteRepo.save(note);

                auditRepo.save(new AuditLog(
                                candidateId,
                                "NOTE",
                                "NOTE_ADDED",
                                actor,
                                "Added " + category + " note",
                                content));

                return saved;
        }

        private Candidate getCandidateOrThrow(Long id) {
                return candidateRepo.findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Candidate not found with ID: " + id));
        }
}
