package com.briefready.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnalysisRequest {

    @NotBlank(message = "Project description cannot be empty")
    @Size(min = 20, max = 10000,
          message = "Project description must be between 20 and 10000 characters")
    private String projectDescription;

    public AnalysisRequest() {
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }
}
