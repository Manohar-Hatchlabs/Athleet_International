package com.athleet.academy.drill.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

/** One node of the academy's activity category tree, e.g. "Dribble", or "U10" under "Age". */
@Entity
@Table(name = "activity_category")
public class ActivityCategory extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    /** Null for a top-level category. */
    @Column(name = "parent_id")
    private UUID parentId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryScope scope;

    @Column(nullable = false)
    private boolean active;

    protected ActivityCategory() {
    }

    public ActivityCategory(UUID organizationId, UUID parentId, String name, CategoryScope scope, boolean active) {
        this.organizationId = organizationId;
        update(parentId, name, scope, active);
    }

    public void update(UUID parentId, String name, CategoryScope scope, boolean active) {
        this.parentId = parentId;
        this.name = name;
        this.scope = scope;
        this.active = active;
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getParentId() { return parentId; }
    public String getName() { return name; }
    public CategoryScope getScope() { return scope; }
    public boolean isActive() { return active; }
}
