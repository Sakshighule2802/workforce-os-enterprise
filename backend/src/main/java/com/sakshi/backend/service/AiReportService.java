package com.sakshi.backend.service;

import com.sakshi.backend.model.Candidate;
import com.sakshi.backend.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiReportService {

    private final CandidateRepository repository;
    private final RestClient restClient;

    @Value("${gemini.api.key}")
    private String apiKey;

    public AiReportService(CandidateRepository repository) {
        this.repository = repository;
        this.restClient = RestClient.create();
    }

    public String generateExecutiveSummary() {
        List<Candidate> candidates = repository.findAll();
        if (candidates.isEmpty()) {
            return "No candidate records found in PostgreSQL. Register candidates in Hiring & Candidates first.";
        }

        String formattedData = candidates.stream()
                .map(c -> String.format(
                        "- %s (%s) | Role: %s (%s) | Stage: %s | Hiring: %s | Training: %s | Assessment: %s | Deployment: %s",
                        c.getFullName(), c.getCandidateCode(), c.getHiringRole(), c.getTechnologyCategory(),
                        c.getLifecycleStage(), c.getRecruitmentStatus(), c.getTrainingStatus(),
                        c.getAssessmentStatus(), c.getDeploymentStatus()))
                .collect(Collectors.joining("\n"));

        String prompt = "You are an Enterprise Workforce Operations Director. Analyze these live records and write a clean, plain-text 4-section executive summary. STRICT FORMATTING RULE: Do NOT use markdown symbols like **, ###, or --- anywhere. Use plain uppercase headings and simple bullet dashes (-).\n\n" +
                "Sections required:\n" +
                "1. PIPELINE CONVERSION & DEPLOYMENT VELOCITY\n" +
                "2. TRAINING & ASSESSMENT GATE STATUS\n" +
                "3. OPERATIONAL BOTTLENECKS & RISKS\n" +
                "4. RECOMMENDED NEXT ACTIONS\n\n" +
                "Live Workforce Records:\n" + formattedData;

        return callGemini(prompt);
    }

    public String matchCandidatesToProject(String projectRequirement) {
        if (projectRequirement == null || projectRequirement.trim().isEmpty()) {
            return "Please enter a client project description first.";
        }
        List<Candidate> eligible = repository.findAll().stream()
                .filter(c -> !"DEPLOYED".equals(c.getDeploymentStatus())
                        && !"REJECTED".equals(c.getRecruitmentStatus()))
                .toList();

        if (eligible.isEmpty()) {
            return "No undeployed candidates are currently available in the pipeline.";
        }

        String candidateData = eligible.stream()
                .map(c -> String.format(
                        "- %s (%s) | Role: %s | Tech: %s | Stage: %s | Training: %s | Assessment: %s | Readiness: %s",
                        c.getFullName(), c.getCandidateCode(), c.getHiringRole(), c.getTechnologyCategory(),
                        c.getLifecycleStage(), c.getTrainingStatus(), c.getAssessmentStatus(), c.getReadinessStatus()))
                .collect(Collectors.joining("\n"));

        String prompt = "You are an Enterprise Resource Allocation Engine. Evaluate the undeployed candidates below against this client project requirement:\n\""
                + projectRequirement +
                "\"\n\nRank the top matching candidates with a Match Score (0-100%) and explain their current Readiness Status (whether they are READY_FOR_DEPLOYMENT or still in Training/Assessment). STRICT FORMATTING RULE: Do NOT use markdown symbols like ** or ### anywhere. Use clean plain text with numbered items.\n\nCandidates:\n"
                + candidateData;

        return callGemini(prompt);
    }

    private String callGemini(String prompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "Gemini API key is missing in application.properties.";
        }

        String host = "generativelanguage" + ".googleapis.com";
        String path = "/v1beta/models/gemini-3.5-flash-lite:generateContent";
        String url = "https://" + host + path + "?key=" + apiKey.trim();

        GeminiRequest requestBody = new GeminiRequest(
                List.of(new Content(List.of(new Part(prompt)))));

        try {
            GeminiResponse response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(GeminiResponse.class);

            if (response != null && response.candidates() != null && !response.candidates().isEmpty()) {
                String raw = response.candidates().get(0).content().parts().get(0).text();
                return raw.replace("**", "").replace("###", "").replace("##", "").trim();
            }
            return "No response generated by Gemini.";
        } catch (Exception e) {
            return "Gemini AI Notice: " + e.getMessage();
        }
    }

    record GeminiRequest(List<Content> contents) {}
    record Content(List<Part> parts) {}
    record Part(String text) {}
    record GeminiResponse(List<GeminiCandidate> candidates) {}
    record GeminiCandidate(Content content) {}
}
