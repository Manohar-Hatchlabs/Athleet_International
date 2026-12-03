package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.Assessment;
import com.athleet.academy.assessment.domain.AssessmentNorm;
import com.athleet.academy.assessment.domain.AssessmentParameter;
import com.athleet.academy.assessment.domain.AssessmentTest;
import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.dto.ReportDtos.NormBand;
import com.athleet.academy.assessment.dto.ReportDtos.NormParameter;
import com.athleet.academy.assessment.dto.ReportDtos.NormSheet;
import com.athleet.academy.assessment.dto.ReportDtos.NormTest;
import com.athleet.academy.assessment.repository.AssessmentNormRepository;
import com.athleet.academy.assessment.repository.AssessmentParameterRepository;
import com.athleet.academy.assessment.repository.AssessmentTestRepository;
import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.ForbiddenException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Benchmark bands per parameter, by gender and age, that give grades 1 to 5. A parameter's bands apply wherever it is
 * assessed, so they are head office's to change, like the test bank.
 */
@Service
public class NormService {

    private final AccessService access;
    private final AssessmentService assessmentService;
    private final AssessmentTestRepository tests;
    private final AssessmentParameterRepository parameters;
    private final AssessmentNormRepository norms;
    private final AuditService audit;

    public NormService(AccessService access, AssessmentService assessmentService, AssessmentTestRepository tests,
                       AssessmentParameterRepository parameters, AssessmentNormRepository norms, AuditService audit) {
        this.access = access;
        this.assessmentService = assessmentService;
        this.tests = tests;
        this.parameters = parameters;
        this.norms = norms;
        this.audit = audit;
    }

    /** The parameters of an assessment's tests that can be graded, with their bands. */
    @Transactional(readOnly = true)
    public NormSheet forAssessment(UUID orgId, UUID assessmentId) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.VIEW);
        Assessment assessment = assessmentService.load(a, assessmentId);
        List<NormTest> out = tests.findAllById(assessment.getTestIds()).stream()
                .sorted(Comparator.comparing(AssessmentTest::getName, String.CASE_INSENSITIVE_ORDER))
                .map(t -> normTest(orgId, t))
                .filter(t -> !t.parameters().isEmpty())
                .toList();
        return new NormSheet(a.allCenters() && a.can(AppModule.ASSESSMENT, AccessLevel.MANAGE), out);
    }

    /** Replaces all of a parameter's bands. */
    @Transactional
    public NormParameter replace(UUID orgId, UUID parameterId, List<NormBand> bands) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.MANAGE);
        if (!a.allCenters()) {
            throw new ForbiddenException("Only head office can change norms.");
        }
        AssessmentParameter p = parameters.lockForUpdate(orgId, parameterId)
                .orElseThrow(() -> new NotFoundException("Parameter not found."));
        if (!gradable(p)) {
            throw new BusinessRuleException("NOT_GRADABLE", "Only numeric parameters that are ranked can have norms.");
        }
        check(p.getBetterWhen(), bands);
        norms.deleteAll(norms.findByParameterId(parameterId));
        norms.flush();
        List<AssessmentNorm> saved = norms.saveAll(bands.stream()
                .map(b -> new AssessmentNorm(orgId, parameterId, b.gender(), b.ageFrom(), b.ageTo(),
                        b.grade2(), b.grade3(), b.grade4(), b.grade5()))
                .toList());
        audit.record(orgId, a.userId(), "ASSESSMENT_NORMS", parameterId, "UPDATE", "bands=" + saved.size());
        return response(p, saved);
    }

    private NormTest normTest(UUID orgId, AssessmentTest t) {
        List<AssessmentParameter> gradable = parameters.findForTest(orgId, t.getId()).stream()
                .filter(NormService::gradable).toList();
        Map<UUID, List<AssessmentNorm>> bands = gradable.isEmpty() ? Map.of()
                : norms.findByParameterIdIn(gradable.stream().map(AssessmentParameter::getId).toList())
                .stream().collect(Collectors.groupingBy(AssessmentNorm::getParameterId));
        return new NormTest(t.getId(), t.getName(), gradable.stream()
                .map(p -> response(p, bands.getOrDefault(p.getId(), List.of()))).toList());
    }

    private static boolean gradable(AssessmentParameter p) {
        return p.getScoreType() == ScoreType.NUMERIC && p.getBetterWhen() != BetterWhen.NOT_RANKED;
    }

    /** Cut-offs must get harder from grade 2 to 5, and bands of one gender must not share an age. */
    private static void check(BetterWhen betterWhen, List<NormBand> bands) {
        for (int i = 0; i < bands.size(); i++) {
            NormBand b = bands.get(i);
            if (b.ageTo() < b.ageFrom()) {
                throw new BusinessRuleException("INVALID_AGES", "Row " + (i + 1) + ": the age range ends before it starts.");
            }
            List<BigDecimal> steps = List.of(b.grade2(), b.grade3(), b.grade4(), b.grade5());
            for (int s = 1; s < steps.size(); s++) {
                int change = steps.get(s).compareTo(steps.get(s - 1));
                if (betterWhen == BetterWhen.HIGHER ? change <= 0 : change >= 0) {
                    throw new BusinessRuleException("INVALID_CUTOFFS", "Row " + (i + 1)
                            + ": the values for grades 2 to 5 must "
                            + (betterWhen == BetterWhen.HIGHER ? "increase" : "decrease") + " step by step.");
                }
            }
            for (int j = 0; j < i; j++) {
                NormBand other = bands.get(j);
                if (other.gender() == b.gender() && b.ageFrom() <= other.ageTo() && other.ageFrom() <= b.ageTo()) {
                    throw new BusinessRuleException("OVERLAPPING_AGES",
                            "Rows " + (j + 1) + " and " + (i + 1) + " cover the same age for the same gender.");
                }
            }
        }
    }

    private static NormParameter response(AssessmentParameter p, List<AssessmentNorm> bands) {
        return new NormParameter(p.getId(), p.getName(), p.getArea(), p.getUnit(), p.getBetterWhen(), bands.stream()
                .sorted(Comparator.comparing((AssessmentNorm n) -> n.getGender() == null ? -1 : n.getGender().ordinal())
                        .thenComparingInt(AssessmentNorm::getAgeFrom))
                .map(n -> new NormBand(n.getGender(), n.getAgeFrom(), n.getAgeTo(), n.getGrade2(), n.getGrade3(),
                        n.getGrade4(), n.getGrade5()))
                .toList());
    }
}
