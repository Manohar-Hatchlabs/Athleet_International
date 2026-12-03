package com.athleet.academy.assessment.dto;

import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.CommentRule;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.domain.TestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public final class AssessmentDtos {

    /** Names: letters, digits and the punctuation test names use ("Sit & Reach", "30m Dash"). */
    private static final String NAME = "^[\\p{L}\\p{N} .,'&()/#:+%-]*$";
    /** Free text and units: anything but markup brackets. */
    private static final String PLAIN = "^[^<>]*$";
    private static final String BAD = "contains invalid characters";

    private AssessmentDtos() {
    }

    public record TestRequest(
            @NotBlank @Size(max = 120) @Pattern(regexp = NAME, message = BAD) String name,
            @Size(max = 1000) @Pattern(regexp = PLAIN, message = BAD) String description,
            @NotNull TestStatus status) {
    }

    public record ParameterRequest(
            @NotBlank @Size(max = 120) @Pattern(regexp = NAME, message = BAD) String name,
            @NotBlank @Size(max = 60) @Pattern(regexp = NAME, message = BAD) String area,
            @Size(max = 500) @Pattern(regexp = PLAIN, message = BAD) String description,
            @Size(max = 30) @Pattern(regexp = PLAIN, message = BAD) String unit,
            @NotNull ScoreType scoreType,
            @NotNull CommentRule commentRule,
            @NotNull BetterWhen betterWhen,
            @Size(max = 20) List<@NotBlank @Size(max = 60) @Pattern(regexp = PLAIN, message = BAD) String> options) {
    }

    public record OrderRequest(@NotEmpty @Size(max = 100) List<@NotNull UUID> parameterIds) {
    }

    public record TestSummary(UUID id, String name, String description, TestStatus status, long parameterCount) {
    }

    public record ParameterResponse(UUID id, String name, String area, String description, String unit,
                                    ScoreType scoreType, CommentRule commentRule, BetterWhen betterWhen,
                                    List<String> options) {
    }

    public record TestDetail(UUID id, String name, String description, TestStatus status,
                             List<ParameterResponse> parameters) {
    }
}
