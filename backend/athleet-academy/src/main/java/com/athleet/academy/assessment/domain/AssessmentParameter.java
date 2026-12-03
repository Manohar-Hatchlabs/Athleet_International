package com.athleet.academy.assessment.domain;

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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** One thing measured by a test, e.g. "30m Dash": area Speed, unit s, numeric, lower is better. */
@Entity
@Table(name = "assessment_parameter")
public class AssessmentParameter extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "test_id", nullable = false, updatable = false)
    private UUID testId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String area;

    private String description;

    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(name = "score_type", nullable = false)
    private ScoreType scoreType;

    @Enumerated(EnumType.STRING)
    @Column(name = "comment_rule", nullable = false)
    private CommentRule commentRule;

    @Enumerated(EnumType.STRING)
    @Column(name = "better_when", nullable = false)
    private BetterWhen betterWhen;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @ElementCollection
    @CollectionTable(name = "assessment_parameter_option", joinColumns = @JoinColumn(name = "parameter_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "label", nullable = false)
    private List<String> options = new ArrayList<>();

    protected AssessmentParameter() {
    }

    public AssessmentParameter(UUID organizationId, UUID testId, int displayOrder) {
        this.organizationId = organizationId;
        this.testId = testId;
        this.displayOrder = displayOrder;
    }

    public void update(String name, String area, String description, String unit, ScoreType scoreType,
                       CommentRule commentRule, BetterWhen betterWhen, List<String> newOptions) {
        this.name = name;
        this.area = area;
        this.description = description;
        this.unit = unit;
        this.scoreType = scoreType;
        this.commentRule = commentRule;
        this.betterWhen = betterWhen;
        if (!options.equals(newOptions)) {
            options.clear();
            options.addAll(newOptions);
        }
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getTestId() { return testId; }
    public String getName() { return name; }
    public String getArea() { return area; }
    public String getDescription() { return description; }
    public String getUnit() { return unit; }
    public ScoreType getScoreType() { return scoreType; }
    public CommentRule getCommentRule() { return commentRule; }
    public BetterWhen getBetterWhen() { return betterWhen; }
    public int getDisplayOrder() { return displayOrder; }
    public List<String> getOptions() { return options; }
}
