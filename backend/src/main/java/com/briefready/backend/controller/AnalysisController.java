package com.briefready.backend.controller;

import com.briefready.backend.model.AnalysisRequest;
import com.briefready.backend.model.AnalysisResponse;
import com.briefready.backend.service.AnalysisService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeProject(
            @Valid @RequestBody AnalysisRequest request) {

        AnalysisResponse response = analysisService.analyze(request);

        return ResponseEntity.ok(response);
    }
}
