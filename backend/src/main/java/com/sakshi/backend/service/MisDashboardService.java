package com.sakshi.backend.service;

import com.sakshi.backend.model.*;
import com.sakshi.backend.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MisDashboardService {

    private final CandidateRepository candidateRepo;
    private final TrainingBatchRepository batchRepo;
    private final CandidateTrainingRepository trainingRepo;
    private final CandidateAssessmentRepository assessmentRepo;

    public MisDashboardService(
            CandidateRepository candidateRepo,
            TrainingBatchRepository batchRepo,
            CandidateTrainingRepository trainingRepo,
            CandidateAssessmentRepository assessmentRepo) {
        this.candidateRepo = candidateRepo;
        this.batchRepo = batchRepo;
        this.trainingRepo = trainingRepo;
        this.assessmentRepo = assessmentRepo;
    }

    public Map<String, Object> getFullOperationalMis() {
        List<Candidate> all = candidateRepo.findAll();
        List<TrainingBatch> batches = batchRepo.findAll();
        List<CandidateTraining> trainings = trainingRepo.findAll();
        List<CandidateAssessment> assessments = assessmentRepo.findAll();

        // 1. Real Database KPIs
        Map<String, Long> kpis = new LinkedHashMap<>();
        kpis.put("totalRegistered", (long) all.size());
        kpis.put("selected", all.stream().filter(c -> Set.of("SELECTED", "OFFER_PENDING", "OFFER_ACCEPTED").contains(c.getRecruitmentStatus())).count());
        kpis.put("inTraining", all.stream().filter(c -> "IN_PROGRESS".equals(c.getTrainingStatus())).count());
        kpis.put("trainingCompleted", all.stream().filter(c -> "COMPLETED".equals(c.getTrainingStatus())).count());
        kpis.put("assessmentPending", all.stream().filter(c -> Set.of("NOT_SCHEDULED", "SCHEDULED", "RETAKE_REQUIRED").contains(c.getAssessmentStatus()) && "COMPLETED".equals(c.getTrainingStatus())).count());
        kpis.put("assessmentPassed", all.stream().filter(c -> "PASSED".equals(c.getAssessmentStatus())).count());
        kpis.put("assessmentFailed", all.stream().filter(c -> "FAILED".equals(c.getAssessmentStatus())).count());
        kpis.put("deploymentReady", all.stream().filter(c -> "READY_FOR_DEPLOYMENT".equals(c.getReadinessStatus())).count());
        kpis.put("awaitingDeployment", all.stream().filter(c -> Set.of("AWAITING_APPROVAL", "AWAITING_ALLOCATION", "DEPLOYMENT_DELAYED").contains(c.getDeploymentStatus())).count());
        kpis.put("totalDeployed", all.stream().filter(c -> "DEPLOYED".equals(c.getDeploymentStatus())).count());
        kpis.put("onHold", all.stream().filter(c -> "ON_HOLD".equals(c.getLifecycleStage())).count());

        // 2. Chart Distributions (Computed dynamically from DB)
        Map<String, Long> hiringDistribution = all.stream()
                .collect(Collectors.groupingBy(Candidate::getRecruitmentStatus, Collectors.counting()));

        Map<String, Long> lifecycleDistribution = all.stream()
                .collect(Collectors.groupingBy(Candidate::getLifecycleStage, Collectors.counting()));

        Map<String, Long> assessmentPerformance = assessments.stream()
                .collect(Collectors.groupingBy(CandidateAssessment::getResultStatus, Collectors.counting()));

        Map<String, Long> readinessDistribution = all.stream()
                .collect(Collectors.groupingBy(Candidate::getReadinessStatus, Collectors.counting()));

        // Training Batch Progress (Average completion % per batch)
        List<Map<String, Object>> batchProgress = batches.stream().map(b -> {
            List<CandidateTraining> batchTrainees = trainings.stream()
                    .filter(t -> b.getId().equals(t.getBatchId())).toList();
            double avgCompletion = batchTrainees.isEmpty() ? 0.0 :
                    batchTrainees.stream().mapToInt(CandidateTraining::getCompletionPercentage).average().orElse(0.0);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("batchId", b.getId());
            row.put("batchName", b.getBatchName());
            row.put("technology", b.getTechnology());
            row.put("trainer", b.getTrainer());
            row.put("traineeCount", batchTrainees.size());
            row.put("avgCompletion", Math.round(avgCompletion));
            row.put("expectedEndDate", b.getExpectedEndDate());
            row.put("status", b.getBatchStatus());
            return row;
        }).toList();

        // 3. Actionable Bottleneck Queues
        Map<String, Object> actionQueues = new LinkedHashMap<>();
        actionQueues.put("awaitingAssessment", all.stream()
                .filter(c -> "COMPLETED".equals(c.getTrainingStatus()) && !"PASSED".equals(c.getAssessmentStatus()))
                .toList());
        actionQueues.put("delayedTraining", all.stream()
                .filter(c -> "BEHIND_SCHEDULE".equals(c.getTrainingStatus()) ||
                        (c.getTrainingEndDate() != null && c.getTrainingEndDate().isBefore(LocalDate.now()) && !"COMPLETED".equals(c.getTrainingStatus())))
                .toList());
        actionQueues.put("awaitingDeployment", all.stream()
                .filter(c -> "PASSED".equals(c.getAssessmentStatus()) && !"DEPLOYED".equals(c.getDeploymentStatus()))
                .toList());
        actionQueues.put("failedAssessments", all.stream()
                .filter(c -> Set.of("FAILED", "RETAKE_REQUIRED").contains(c.getAssessmentStatus()))
                .toList());
        actionQueues.put("operationalReview", all.stream()
                .filter(c -> Set.of("ON_HOLD", "DEPLOYMENT_DELAYED", "TRAINING_DROPPED").contains(c.getLifecycleStage()))
                .toList());
        actionQueues.put("upcomingBatchCompletions", batches.stream()
                .filter(b -> b.getExpectedEndDate() != null && !b.getExpectedEndDate().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(TrainingBatch::getExpectedEndDate))
                .limit(5)
                .toList());

        Map<String, Object> mis = new LinkedHashMap<>();
        mis.put("kpis", kpis);
        mis.put("hiringDistribution", hiringDistribution);
        mis.put("lifecycleDistribution", lifecycleDistribution);
        mis.put("assessmentPerformance", assessmentPerformance);
        mis.put("readinessDistribution", readinessDistribution);
        mis.put("batchProgress", batchProgress);
        mis.put("actionQueues", actionQueues);
        return mis;
    }
}
