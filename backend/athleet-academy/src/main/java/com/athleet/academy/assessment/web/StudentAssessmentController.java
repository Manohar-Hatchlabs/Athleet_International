package com.athleet.academy.assessment.web;

import com.athleet.academy.assessment.dto.ScoringDtos.StudentAssessment;
import com.athleet.academy.assessment.service.StudentAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/students/{studentId}/assessments")
@Tag(name = "Assessments and scores")
public class StudentAssessmentController {

    private final StudentAssessmentService results;

    public StudentAssessmentController(StudentAssessmentService results) {
        this.results = results;
    }

    @Operation(summary = "A student's results from completed assessments, newest first")
    @GetMapping
    public List<StudentAssessment> results(@PathVariable UUID orgId, @PathVariable UUID studentId) {
        return results.results(orgId, studentId);
    }
}
