package com.athleet.academy.drill.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A drill in the academy's library: what it is for, how to set it up and run it, with pictures and a video link. */
@Entity
@Table(name = "coaching_drill")
public class CoachingDrill extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(nullable = false)
    private String name;

    private String objective;

    private String setup;

    private String instructions;

    @Column(name = "coaching_points")
    private String coachingPoints;

    @Column(name = "video_url")
    private String videoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DrillStatus status;

    @Column(name = "created_by_user_id", nullable = false, updatable = false)
    private UUID createdByUserId;

    /** Stored file ids of the pictures, in order. Batched so a page of drills loads them in one query. */
    @ElementCollection
    @CollectionTable(name = "coaching_drill_media", joinColumns = @JoinColumn(name = "drill_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "file_id", nullable = false)
    @BatchSize(size = 100)
    private List<UUID> mediaFileIds = new ArrayList<>();

    protected CoachingDrill() {
    }

    public CoachingDrill(UUID organizationId, UUID createdByUserId) {
        this.organizationId = organizationId;
        this.createdByUserId = createdByUserId;
    }

    public void update(UUID categoryId, String name, String objective, String setup, String instructions,
                       String coachingPoints, String videoUrl, DrillStatus status) {
        this.categoryId = categoryId;
        this.name = name;
        this.objective = objective;
        this.setup = setup;
        this.instructions = instructions;
        this.coachingPoints = coachingPoints;
        this.videoUrl = videoUrl;
        this.status = status;
    }

    public void replaceMedia(List<UUID> fileIds) {
        if (!mediaFileIds.equals(fileIds)) {
            mediaFileIds.clear();
            mediaFileIds.addAll(fileIds);
        }
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getObjective() { return objective; }
    public String getSetup() { return setup; }
    public String getInstructions() { return instructions; }
    public String getCoachingPoints() { return coachingPoints; }
    public String getVideoUrl() { return videoUrl; }
    public DrillStatus getStatus() { return status; }
    public List<UUID> getMediaFileIds() { return mediaFileIds; }
}
