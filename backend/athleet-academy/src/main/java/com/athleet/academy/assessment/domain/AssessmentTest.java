package com.athleet.academy.assessment.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

/** One test of the academy's test bank, e.g. "Health-Related Fitness Test". */
@Entity
@Table(name = "assessment_test")
public class AssessmentTest extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestStatus status;

    @Column(name = "created_by_user_id", nullable = false, updatable = false)
    private UUID createdByUserId;

    protected AssessmentTest() {
    }

    public AssessmentTest(UUID organizationId, UUID createdByUserId, String name, String description, TestStatus status) {
        this.organizationId = organizationId;
        this.createdByUserId = createdByUserId;
        update(name, description, status);
    }

    public void update(String name, String description, TestStatus status) {
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public UUID getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public TestStatus getStatus() { return status; }
}
