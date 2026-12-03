package com.athleet.academy.assessment.web;

import com.athleet.academy.assessment.service.ScoreImportService;
import com.athleet.academy.student.dto.StudentDtos.ImportResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

/** Scores of a batch from a CSV file: download the template, check a file, import it. */
@RestController
@RequestMapping("/api/v1/orgs/{orgId}/assessments/{assessmentId}/batches/{batchId}/import")
@Tag(name = "Assessments and scores")
public class ScoreImportController {

    private final ScoreImportService imports;

    public ScoreImportController(ScoreImportService imports) {
        this.imports = imports;
    }

    @Operation(summary = "The batch's students and parameters as a CSV file")
    @GetMapping("/template")
    public ResponseEntity<byte[]> template(@PathVariable UUID orgId, @PathVariable UUID assessmentId,
                                           @PathVariable UUID batchId) {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("assessment-scores.csv").build().toString())
                .body(imports.template(orgId, assessmentId, batchId));
    }

    /** {@code dryRun=true} (the default) only checks the file; {@code false} imports it when there are no errors. */
    @Operation(summary = "Check or import a CSV file of scores")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult run(@PathVariable UUID orgId, @PathVariable UUID assessmentId, @PathVariable UUID batchId,
                            @RequestParam("file") MultipartFile file,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate assessedOn,
                            @RequestParam(defaultValue = "true") boolean dryRun) {
        return imports.run(orgId, assessmentId, batchId, file, assessedOn, dryRun);
    }
}
