package com.briefready.backend.model;

import java.util.List;

public class AnalysisResponse {

    private String originalRequest;
    private List<String> confirmedRequirements;
    private List<String> unclearRequirements;
    private List<String> missingInformation;
    private List<String> deliverables;
    private List<String> clarificationQuestions;
    private int completenessScore;
    private String completenessLevel;
    private List<String> scopeRisks;

    public AnalysisResponse() {
    }

    public String getOriginalRequest() {
        return originalRequest;
    }

    public void setOriginalRequest(String originalRequest) {
        this.originalRequest = originalRequest;
    }

    public List<String> getConfirmedRequirements() {
        return confirmedRequirements;
    }

    public void setConfirmedRequirements(List<String> confirmedRequirements) {
        this.confirmedRequirements = confirmedRequirements;
    }

    public List<String> getUnclearRequirements() {
        return unclearRequirements;
    }

    public void setUnclearRequirements(List<String> unclearRequirements) {
        this.unclearRequirements = unclearRequirements;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(List<String> missingInformation) {
        this.missingInformation = missingInformation;
    }

    public List<String> getDeliverables() {
        return deliverables;
    }

    public void setDeliverables(List<String> deliverables) {
        this.deliverables = deliverables;
    }

    public List<String> getClarificationQuestions() {
        return clarificationQuestions;
    }

    public void setClarificationQuestions(List<String> clarificationQuestions) {
        this.clarificationQuestions = clarificationQuestions;
    }

    public int getCompletenessScore() {
        return completenessScore;
    }

    public void setCompletenessScore(int completenessScore) {
        this.completenessScore = completenessScore;
    }

    public String getCompletenessLevel() {
        return completenessLevel;
    }

    public void setCompletenessLevel(String completenessLevel) {
        this.completenessLevel = completenessLevel;
    }

    public List<String> getScopeRisks() {
        return scopeRisks;
    }

    public void setScopeRisks(List<String> scopeRisks) {
        this.scopeRisks = scopeRisks;
    }
}
