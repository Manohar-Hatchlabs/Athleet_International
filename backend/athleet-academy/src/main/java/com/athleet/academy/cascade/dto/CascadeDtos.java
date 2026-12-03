package com.athleet.academy.cascade.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public final class CascadeDtos {

    private CascadeDtos() {
    }

    /** What can be copied from a primary academy to its affiliates. */
    public enum CascadeType {
        DRILLS, CATEGORIES, TESTS
    }

    public record CascadeRequest(
            @NotNull CascadeType type,
            @NotEmpty @Size(max = 100) List<@NotNull UUID> itemIds,
            @NotEmpty @Size(max = 20) List<@NotNull UUID> academyIds) {
    }

    public record Choice(UUID id, String name) {
    }

    /** What the primary academy has of one type, and the affiliates the caller may copy it into. */
    public record CascadeOptions(List<Choice> items, List<Choice> academies) {
    }

    /** @param copied names created in this academy; @param skipped names it already had */
    public record AcademyResult(UUID academyId, String academy, List<String> copied, List<String> skipped) {
    }

    public record CascadeResult(List<AcademyResult> academies) {
    }
}
