package com.athleet.academy.assessment.web;

import com.athleet.academy.assessment.dto.ScoringDtos.AssessmentDetail;
import com.athleet.academy.assessment.dto.ScoringDtos.AssessmentRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.AssessmentSummary;
import com.athleet.academy.assessment.dto.ScoringDtos.CompleteRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.Progress;
import com.athleet.academy.assessment.dto.ScoringDtos.ReopenRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.SaveScoresRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.ScoreSheet;
import com.athleet.academy.assessment.dto.ScoringDtos.SetupOptions;
import com.athleet.academy.assessment.service.AssessmentService;
import com.athleet.academy.assessment.service.ScoreService;
import com.athleet.core.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}/assessments")
@Tag(name = "Assessments and scores")
public class AssessmentController {

    private final AssessmentService assessments;
    private final ScoreService scores;

    public AssessmentController(AssessmentService assessments, ScoreService scores) {
        this.assessments = assessments;
        this.scores = scores;
    }

    @Operation(summary = "Tests, batches and staff that can go into an assessment")
    @GetMapping("/options")
    public SetupOptions options(@PathVariable UUID orgId) {
        return assessments.options(orgId);
    }

    @Operation(summary = "List assessments, newest first")
    @GetMapping
    public PageResponse<AssessmentSummary> list(@PathVariable UUID orgId,
                                                @RequestParam(required = false) UUID centerId,
                                                @RequestParam(required = false) @Size(max = 100) String search,
                                                @RequestParam(defaultValue = "ALL") Progress progress,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return assessments.list(orgId, centerId, search, progress, page, size);
    }

    @Operation(summary = "An assessment with the progress of its batches")
    @GetMapping("/{assessmentId}")
    public AssessmentDetail get(@PathVariable UUID orgId, @PathVariable UUID assessmentId) {
        return assessments.get(orgId, assessmentId);
    }

    @Operation(summary = "Create an assessment")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentDetail create(@PathVariable UUID orgId, @Valid @RequestBody AssessmentRequest request) {
        return assessments.create(orgId, request);
    }

    @Operation(summary = "Change an assessment")
    @PutMapping("/{assessmentId}")
    public AssessmentDetail update(@PathVariable UUID orgId, @PathVariable UUID assessmentId,
                                   @Valid @RequestBody AssessmentRequest request) {
        return assessments.update(orgId, assessmentId, request);
    }

    @Operation(summary = "Delete an assessment that has no scores")
    @DeleteMapping("/{assessmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID orgId, @PathVariable UUID assessmentId) {
        assessments.delete(orgId, assessmentId);
    }

    @Operation(summary = "The score sheet of one batch")
    @GetMapping("/{assessmentId}/batches/{batchId}")
    public ScoreSheet sheet(@PathVariable UUID orgId, @PathVariable UUID assessmentId, @PathVariable UUID batchId) {
        return scores.sheet(orgId, assessmentId, batchId);
    }

    @Operation(summary = "Save changed scores as a draft, all or nothing")
    @PutMapping("/{assessmentId}/batches/{batchId}/scores")
    public ScoreSheet save(@PathVariable UUID orgId, @PathVariable UUID assessmentId, @PathVariable UUID batchId,
                           @Valid @RequestBody SaveScoresRequest request) {
        return scores.save(orgId, assessmentId, batchId, request);
    }

    @Operation(summary = "Complete a batch's scores")
    @PostMapping("/{assessmentId}/batches/{batchId}/complete")
    public ScoreSheet complete(@PathVariable UUID orgId, @PathVariable UUID assessmentId, @PathVariable UUID batchId,
                               @Valid @RequestBody CompleteRequest request) {
        return scores.complete(orgId, assessmentId, batchId, request);
    }

    @Operation(summary = "Reopen completed scores, with a reason (head office)")
    @PostMapping("/{assessmentId}/batches/{batchId}/reopen")
    public ScoreSheet reopen(@PathVariable UUID orgId, @PathVariable UUID assessmentId, @PathVariable UUID batchId,
                             @Valid @RequestBody ReopenRequest request) {
        return scores.reopen(orgId, assessmentId, batchId, request);
    }
}
