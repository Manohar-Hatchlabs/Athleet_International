package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.AssessmentParameter;
import com.athleet.academy.assessment.domain.AssessmentTest;
import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.CommentRule;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.domain.TestStatus;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterRequest;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterResponse;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestDetail;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestRequest;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestSummary;
import com.athleet.academy.assessment.repository.AssessmentNormRepository;
import com.athleet.academy.assessment.repository.AssessmentParameterRepository;
import com.athleet.academy.assessment.repository.AssessmentRepository;
import com.athleet.academy.assessment.repository.AssessmentScoreRepository;
import com.athleet.academy.assessment.repository.AssessmentTestRepository;
import com.athleet.academy.common.Text;
import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.ConflictException;
import com.athleet.core.common.error.ForbiddenException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.common.paging.PageResponse;
import com.athleet.core.common.paging.Pages;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The academy's test bank: tests and the parameters they measure. A test bank is shared by every class, so anyone with
 * ASSESSMENT access can read it but only head office can change it.
 */
@Service
public class TestBankService {

    private static final int MAX_PARAMETERS = 100;
    private static final int MAX_AREAS = 50;
    private static final String SAMPLE_NAME = "Health-Related Fitness Test";

    private final AccessService access;
    private final AssessmentTestRepository tests;
    private final AssessmentParameterRepository parameters;
    private final AssessmentRepository assessments;
    private final AssessmentScoreRepository scores;
    private final AssessmentNormRepository norms;
    private final AuditService audit;

    public TestBankService(AccessService access, AssessmentTestRepository tests,
                           AssessmentParameterRepository parameters, AssessmentRepository assessments,
                           AssessmentScoreRepository scores, AssessmentNormRepository norms,
                           AuditService audit) {
        this.access = access;
        this.tests = tests;
        this.parameters = parameters;
        this.assessments = assessments;
        this.scores = scores;
        this.norms = norms;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageResponse<TestSummary> list(UUID orgId, TestStatus status, String search, int page, int size) {
        requireView(orgId);
        Page<AssessmentTest> found = tests.search(orgId, status, Text.likePattern(search),
                Pages.of(page, size, null, Map.of(), Sort.unsorted()));
        Map<UUID, Long> counts = parameterCounts(found.getContent());
        return PageResponse.of(found, t -> summary(t, counts.getOrDefault(t.getId(), 0L)));
    }

    @Transactional(readOnly = true)
    public TestDetail get(UUID orgId, UUID testId) {
        requireView(orgId);
        return detail(load(orgId, testId));
    }

    @Transactional(readOnly = true)
    public List<String> areas(UUID orgId, String search) {
        requireView(orgId);
        return parameters.areas(orgId, Text.likePattern(search), PageRequest.of(0, MAX_AREAS));
    }

    @Transactional
    public TestDetail create(UUID orgId, TestRequest r) {
        OrgAccess a = requireChange(orgId);
        String name = Text.clean(r.name());
        if (tests.existsByOrganizationIdAndNameIgnoreCase(orgId, name)) {
            throw duplicateTest();
        }
        AssessmentTest test = tests.save(new AssessmentTest(orgId, a.userId(), name,
                Text.clean(r.description()), r.status()));
        audit.record(orgId, a.userId(), "ASSESSMENT_TEST", test.getId(), "CREATE", null);
        return detail(test);
    }

    @Transactional
    public TestDetail update(UUID orgId, UUID testId, TestRequest r) {
        OrgAccess a = requireChange(orgId);
        AssessmentTest test = load(orgId, testId);
        String name = Text.clean(r.name());
        if (tests.existsByOrganizationIdAndNameIgnoreCaseAndIdNot(orgId, name, testId)) {
            throw duplicateTest();
        }
        test.update(name, Text.clean(r.description()), r.status());
        audit.record(orgId, a.userId(), "ASSESSMENT_TEST", testId, "UPDATE", "status=" + r.status());
        return detail(test);
    }

    /** Parameters go with the test (database cascade). A test that an assessment uses stays. */
    @Transactional
    public void delete(UUID orgId, UUID testId) {
        OrgAccess a = requireChange(orgId);
        AssessmentTest test = load(orgId, testId);
        if (assessments.usesTest(testId)) {
            throw new BusinessRuleException("IN_USE", "An assessment uses this test. Make it inactive instead.");
        }
        tests.delete(test);
        audit.record(orgId, a.userId(), "ASSESSMENT_TEST", testId, "DELETE", null);
    }

    @Transactional
    public ParameterResponse addParameter(UUID orgId, UUID testId, ParameterRequest r) {
        OrgAccess a = requireChange(orgId);
        load(orgId, testId);
        if (parameters.countByTestId(testId) >= MAX_PARAMETERS) {
            throw new BusinessRuleException("TOO_MANY_PARAMETERS",
                    "A test can have at most " + MAX_PARAMETERS + " parameters.");
        }
        if (parameters.existsByTestIdAndNameIgnoreCase(testId, Text.clean(r.name()))) {
            throw duplicateParameter();
        }
        AssessmentParameter p = new AssessmentParameter(orgId, testId, parameters.maxDisplayOrder(testId) + 1);
        apply(p, r);
        parameters.save(p);
        audit.record(orgId, a.userId(), "ASSESSMENT_PARAMETER", p.getId(), "CREATE", "test=" + testId);
        return response(p);
    }

    @Transactional
    public ParameterResponse updateParameter(UUID orgId, UUID testId, UUID parameterId, ParameterRequest r) {
        OrgAccess a = requireChange(orgId);
        AssessmentParameter p = loadParameter(orgId, testId, parameterId);
        if (parameters.existsByTestIdAndNameIgnoreCaseAndIdNot(testId, Text.clean(r.name()), parameterId)) {
            throw duplicateParameter();
        }
        checkScoresStillFit(p, r);
        checkNormsStillFit(p, r);
        apply(p, r);
        audit.record(orgId, a.userId(), "ASSESSMENT_PARAMETER", parameterId, "UPDATE", "test=" + testId);
        return response(p);
    }

    @Transactional
    public void deleteParameter(UUID orgId, UUID testId, UUID parameterId) {
        OrgAccess a = requireChange(orgId);
        AssessmentParameter p = loadParameter(orgId, testId, parameterId);
        if (scores.existsByParameterId(parameterId)) {
            throw new BusinessRuleException("IN_USE", "Scores have been entered for this parameter, so it cannot be deleted.");
        }
        parameters.delete(p);
        audit.record(orgId, a.userId(), "ASSESSMENT_PARAMETER", parameterId, "DELETE", "test=" + testId);
    }

    /** The new order must name every parameter of the test exactly once. */
    @Transactional
    public TestDetail reorder(UUID orgId, UUID testId, List<UUID> parameterIds) {
        OrgAccess a = requireChange(orgId);
        AssessmentTest test = load(orgId, testId);
        Map<UUID, AssessmentParameter> current = parameters.findForTest(orgId, testId).stream()
                .collect(Collectors.toMap(AssessmentParameter::getId, Function.identity(), (x, y) -> x, HashMap::new));
        Set<UUID> wanted = new HashSet<>(parameterIds);
        if (wanted.size() != parameterIds.size() || !wanted.equals(current.keySet())) {
            throw new BusinessRuleException("ORDER_MISMATCH",
                    "The list of parameters has changed. Reload and try again.");
        }
        for (int i = 0; i < parameterIds.size(); i++) {
            current.get(parameterIds.get(i)).setDisplayOrder(i + 1);
        }
        audit.record(orgId, a.userId(), "ASSESSMENT_TEST", testId, "REORDER", null);
        parameters.flush();
        return detail(test);
    }

    /** The fitness test used by AJSDP in Acadware, as a starting point an academy can edit. */
    @Transactional
    public TestDetail addSample(UUID orgId) {
        OrgAccess a = requireChange(orgId);
        if (tests.existsByOrganizationIdAndNameIgnoreCase(orgId, SAMPLE_NAME)) {
            throw duplicateTest();
        }
        AssessmentTest test = tests.save(new AssessmentTest(orgId, a.userId(), SAMPLE_NAME,
                "Anthropometrics, endurance, speed, agility, balance, strength and flexibility.", TestStatus.ACTIVE));
        List<ParameterRequest> sample = List.of(
                numeric("Weight", "Anthropometrics", "kg", BetterWhen.NOT_RANKED),
                numeric("Height", "Anthropometrics", "cm", BetterWhen.NOT_RANKED),
                numeric("Beep Test", "Endurance", "level", BetterWhen.HIGHER),
                numeric("30m Dash", "Speed", "s", BetterWhen.LOWER),
                numeric("20m Dash", "Speed", "s", BetterWhen.LOWER),
                numeric("T-Test", "Agility", "s", BetterWhen.LOWER),
                new ParameterRequest("BESS", "Balance", null, "stage", ScoreType.DROPDOWN, CommentRule.OPTIONAL,
                        BetterWhen.HIGHER, List.of("Stage 1", "Stage 2", "Stage 3", "Stage 4")),
                numeric("Seated Medicine Ball Chest Pass", "Upper Body", "m", BetterWhen.HIGHER),
                numeric("Standing Broad Jump", "Lower Body", "m", BetterWhen.HIGHER),
                numeric("Sit & Reach", "Flexibility", "cm", BetterWhen.HIGHER));
        List<AssessmentParameter> created = new ArrayList<>();
        for (int i = 0; i < sample.size(); i++) {
            AssessmentParameter p = new AssessmentParameter(orgId, test.getId(), i + 1);
            apply(p, sample.get(i));
            created.add(p);
        }
        parameters.saveAll(created);
        audit.record(orgId, a.userId(), "ASSESSMENT_TEST", test.getId(), "CREATE", "sample");
        return detail(test, created);
    }

    private static ParameterRequest numeric(String name, String area, String unit, BetterWhen betterWhen) {
        return new ParameterRequest(name, area, null, unit, ScoreType.NUMERIC, CommentRule.OPTIONAL, betterWhen, null);
    }

    private void requireView(UUID orgId) {
        access.require(orgId, AppModule.ASSESSMENT, AccessLevel.VIEW);
    }

    private OrgAccess requireChange(UUID orgId) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.MANAGE);
        if (!a.allCenters()) {
            throw new ForbiddenException("Only head office can change the test bank.");
        }
        return a;
    }

    private AssessmentTest load(UUID orgId, UUID testId) {
        return tests.findByIdAndOrganizationId(testId, orgId)
                .orElseThrow(() -> new NotFoundException("Test not found."));
    }

    private AssessmentParameter loadParameter(UUID orgId, UUID testId, UUID parameterId) {
        return parameters.findByIdAndTestIdAndOrganizationId(parameterId, testId, orgId)
                .orElseThrow(() -> new NotFoundException("Parameter not found."));
    }

    /**
     * Areas are typed freely, so one that differs only in case from an area already in use takes that spelling.
     * The parameter being saved does not count, which lets the only user of an area correct its capitals.
     */
    private String areaSpelling(AssessmentParameter p, String typed) {
        String area = Text.clean(typed);
        return parameters.spellingsOfArea(p.getOrganizationId(), area, p.getId(), PageRequest.of(0, 1))
                .stream().findFirst().orElse(area);
    }

    /** Once scored, a parameter keeps its type, and every option someone was given. */
    private void checkScoresStillFit(AssessmentParameter p, ParameterRequest r) {
        if (!scores.existsByParameterId(p.getId())) {
            return;
        }
        if (r.scoreType() != p.getScoreType()) {
            throw new BusinessRuleException("IN_USE", "Scores have been entered, so the type cannot change.");
        }
        List<String> kept = r.options() == null ? List.of() : r.options().stream().map(Text::clean).toList();
        if (r.scoreType() == ScoreType.DROPDOWN && !kept.containsAll(scores.optionsInUse(p.getId()))) {
            throw new BusinessRuleException("IN_USE", "An option that students were scored with cannot be removed or renamed.");
        }
    }

    /** Benchmark bands only make sense for the type and direction they were written for. */
    private void checkNormsStillFit(AssessmentParameter p, ParameterRequest r) {
        if ((r.scoreType() != p.getScoreType() || r.betterWhen() != p.getBetterWhen())
                && norms.existsByParameterId(p.getId())) {
            throw new BusinessRuleException("IN_USE",
                    "This parameter has norms. Remove them before changing its type or which result is better.");
        }
    }

    /** A numeric parameter needs a unit and has no options; a dropdown needs at least two different options. */
    private void apply(AssessmentParameter p, ParameterRequest r) {
        String unit = Text.clean(r.unit());
        List<String> options = List.of();
        if (r.scoreType() == ScoreType.DROPDOWN) {
            options = r.options() == null ? List.of() : r.options().stream().map(Text::clean).toList();
            if (options.size() < 2) {
                throw new BusinessRuleException("OPTIONS_REQUIRED", "Add at least two options to choose from.");
            }
            long distinct = options.stream().map(o -> o.toLowerCase(Locale.ROOT)).distinct().count();
            if (distinct != options.size()) {
                throw new BusinessRuleException("DUPLICATE_OPTION", "Each option must be different.");
            }
        } else if (unit == null) {
            throw new BusinessRuleException("UNIT_REQUIRED", "Enter the unit a numeric value is measured in.");
        }
        p.update(Text.clean(r.name()), areaSpelling(p, r.area()), Text.clean(r.description()), unit,
                r.scoreType(), r.commentRule(), r.betterWhen(), options);
    }

    private Map<UUID, Long> parameterCounts(List<AssessmentTest> found) {
        if (found.isEmpty()) {
            return Map.of();
        }
        return parameters.countByTestIds(found.stream().map(AssessmentTest::getId).toList()).stream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
    }

    private TestDetail detail(AssessmentTest test) {
        return detail(test, parameters.findForTest(test.getOrganizationId(), test.getId()));
    }

    private static TestDetail detail(AssessmentTest test, List<AssessmentParameter> list) {
        return new TestDetail(test.getId(), test.getName(), test.getDescription(), test.getStatus(),
                list.stream().map(TestBankService::response).toList());
    }

    private static TestSummary summary(AssessmentTest t, long parameterCount) {
        return new TestSummary(t.getId(), t.getName(), t.getDescription(), t.getStatus(), parameterCount);
    }

    static ParameterResponse response(AssessmentParameter p) {
        return new ParameterResponse(p.getId(), p.getName(), p.getArea(), p.getDescription(), p.getUnit(),
                p.getScoreType(), p.getCommentRule(), p.getBetterWhen(), List.copyOf(p.getOptions()));
    }

    private static ConflictException duplicateTest() {
        return new ConflictException("A test with this name already exists.");
    }

    private static ConflictException duplicateParameter() {
        return new ConflictException("This test already has a parameter with that name.");
    }
}
