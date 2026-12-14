package com.sakshi.backend.controller;

import com.sakshi.backend.service.AiReportService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final AiReportService aiReportService;

    public ReportController(AiReportService aiReportService) {
        this.aiReportService = aiReportService;
    }

    @GetMapping("/summary")
    public Map<String, String> getExecutiveSummary() {
        return Map.of("summary", aiReportService.generateExecutiveSummary());
    }

    @PostMapping("/match-job")
    public Map<String, String> matchCandidatesToProject(@RequestBody Map<String, String> payload) {
        String requirement = payload.getOrDefault("jobDescription", "");
        return Map.of("matches", aiReportService.matchCandidatesToProject(requirement));
    }
}
