package com.athleet.academy.assessment.domain;

import com.athleet.academy.student.domain.Gender;
import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One benchmark band of a numeric parameter: for students of a gender and age range, the result needed for grades 2 to 5.
 * "Needed" means at least that value when higher is better, and at most that value when lower is better.
 */
@Entity
@Table(name = "assessment_norm")
public class AssessmentNorm extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "parameter_id", nullable = false, updatable = false)
    private UUID parameterId;

    /** Null for a band that applies to any gender. */
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "age_from", nullable = false)
    private int ageFrom;

    @Column(name = "age_to", nullable = false)
    private int ageTo;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal grade2;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal grade3;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal grade4;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal grade5;

    protected AssessmentNorm() {
    }

    public AssessmentNorm(UUID organizationId, UUID parameterId, Gender gender, int ageFrom, int ageTo,
                          BigDecimal grade2, BigDecimal grade3, BigDecimal grade4, BigDecimal grade5) {
        this.organizationId = organizationId;
        this.parameterId = parameterId;
        this.gender = gender;
        this.ageFrom = ageFrom;
        this.ageTo = ageTo;
        this.grade2 = grade2;
        this.grade3 = grade3;
        this.grade4 = grade4;
        this.grade5 = grade5;
    }

    public UUID getParameterId() { return parameterId; }
    public Gender getGender() { return gender; }
    public int getAgeFrom() { return ageFrom; }
    public int getAgeTo() { return ageTo; }
    public BigDecimal getGrade2() { return grade2; }
    public BigDecimal getGrade3() { return grade3; }
    public BigDecimal getGrade4() { return grade4; }
    public BigDecimal getGrade5() { return grade5; }
}
