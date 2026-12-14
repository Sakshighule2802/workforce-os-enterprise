package com.sakshi.backend.controller;

import com.sakshi.backend.service.AiReportService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:4200")
public class ReportController {

    private final AiReportService aiReportService;

    public ReportController(AiReportService aiReportService) {
        this.aiReportService = aiReportService;
    }

    @GetMapping("/summary")
    public Map<String, String> getAiSummary() {
        String summary = aiReportService.generateExecutiveSummary();
        return Map.of("summary", summary);
    }

    @PostMapping("/match-job")
    public Map<String, String> matchJob(@RequestBody Map<String, String> payload) {
        String jd = payload.getOrDefault("jobDescription", "");
        return Map.of("matches", aiReportService.matchCandidatesToJob(jd));
    }

}
