package com.athleet.academy.drill.dto;

import com.athleet.academy.drill.domain.CategoryScope;
import com.athleet.academy.drill.domain.DrillStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class DrillDtos {

    private DrillDtos() {
    }

    public record CategoryRequest(
            @NotBlank @Size(max = 80) String name,
            UUID parentId,
            @NotNull CategoryScope scope,
            @NotNull Boolean active) {
    }

    /** @param path the names from the top of the tree, e.g. "Age › U10"; @param drills drills filed directly under it */
    public record CategoryResponse(UUID id, UUID parentId, String name, String path, int level, CategoryScope scope,
                                   boolean active, long drills) {
    }

    public record DrillRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 1000) String objective,
            @Size(max = 2000) String setup,
            @Size(max = 4000) String instructions,
            @Size(max = 2000) String coachingPoints,
            UUID categoryId,
            @Size(max = 500) String videoUrl,
            @NotNull DrillStatus status,
            @Size(max = 6) List<@NotNull UUID> mediaFileIds) {
    }

    public record DrillSummary(UUID id, String name, String objective, UUID categoryId, String category,
                               DrillStatus status, String coverUrl, int pictures, boolean hasVideo) {
    }

    /** @param url a short-lived signed link for an image tag */
    public record DrillMedia(UUID fileId, String url) {
    }

    public record DrillDetail(UUID id, String name, String objective, String setup, String instructions,
                              String coachingPoints, UUID categoryId, String category, String videoUrl,
                              DrillStatus status, List<DrillMedia> media, Instant updatedAt) {
    }
}
