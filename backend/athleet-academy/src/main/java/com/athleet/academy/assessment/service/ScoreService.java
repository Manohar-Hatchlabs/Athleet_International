package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.Assessment;
import com.athleet.academy.assessment.domain.AssessmentBatch;
import com.athleet.academy.assessment.domain.AssessmentParameter;
import com.athleet.academy.assessment.domain.AssessmentScore;
import com.athleet.academy.assessment.domain.AssessmentTest;
import com.athleet.academy.assessment.domain.CommentRule;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.domain.ScoringStatus;
import com.athleet.academy.assessment.dto.ScoringDtos.Cell;
import com.athleet.academy.assessment.dto.ScoringDtos.CellRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.CompleteRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.GridStudent;
import com.athleet.academy.assessment.dto.ScoringDtos.GridTest;
import com.athleet.academy.assessment.dto.ScoringDtos.ReopenRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.SaveScoresRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.ScoreSheet;
import com.athleet.academy.assessment.repository.AssessmentBatchRepository;
import com.athleet.academy.assessment.repository.AssessmentParameterRepository;
import com.athleet.academy.assessment.repository.AssessmentScoreRepository;
import com.athleet.academy.assessment.repository.AssessmentTestRepository;
import com.athleet.academy.attendance.service.AttendanceClock;
import com.athleet.academy.center.domain.Batch;
import com.athleet.academy.center.domain.Center;
import com.athleet.academy.center.repository.BatchRepository;
import com.athleet.academy.center.repository.CenterRepository;
import com.athleet.academy.common.Text;
import com.athleet.academy.student.domain.Student;
import com.athleet.academy.student.repository.StudentRepository;
import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.ForbiddenException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The score sheet of one batch in an assessment: the active students down the side, the parameters of the assessment's
 * tests across the top. A sheet is a draft until completed; only head office can reopen a completed one.
 */
@Service
public class ScoreService {

    private final AccessService access;
    private final AssessmentService assessmentService;
    private final AssessmentBatchRepository assessmentBatches;
    private final AssessmentScoreRepository scores;
    private final AssessmentTestRepository tests;
    private final AssessmentParameterRepository parameters;
    private final BatchRepository batches;
    private final CenterRepository centers;
    private final StudentRepository students;
    private final AttendanceClock clock;
    private final AuditService audit;

    public ScoreService(AccessService access, AssessmentService assessmentService,
                        AssessmentBatchRepository assessmentBatches, AssessmentScoreRepository scores,
                        AssessmentTestRepository tests, AssessmentParameterRepository parameters,
                        BatchRepository batches, CenterRepository centers, StudentRepository students,
                        AttendanceClock clock, AuditService audit) {
        this.access = access;
        this.assessmentService = assessmentService;
        this.assessmentBatches = assessmentBatches;
        this.scores = scores;
        this.tests = tests;
        this.parameters = parameters;
        this.batches = batches;
        this.centers = centers;
        this.students = students;
        this.clock = clock;
        this.audit = audit;
    }

    /** One batch's sheet, already checked against the caller's scope. */
    record SheetRef(OrgAccess access, Assessment assessment, AssessmentBatch row) {
    }

    @Transactional(readOnly = true)
    public ScoreSheet sheet(UUID orgId, UUID assessmentId, UUID batchId) {
        return build(open(orgId, assessmentId, batchId, AccessLevel.VIEW));
    }

    @Transactional
    public ScoreSheet save(UUID orgId, UUID assessmentId, UUID batchId, SaveScoresRequest r) {
        SheetRef ref = open(orgId, assessmentId, batchId, AccessLevel.MANAGE);
        requireDraft(ref.row());
        checkVersion(ref.row(), r.version());
        checkDate(ref.assessment(), r.assessedOn());
        write(ref, r.cells());
        ref.row().saved(r.assessedOn(), ref.access().userId(), clock.now());
        assessmentBatches.flush();
        audit.record(orgId, ref.access().userId(), "ASSESSMENT_SCORES", ref.row().getId(), "SAVE",
                "cells=" + r.cells().size());
        return build(ref);
    }

    @Transactional
    public ScoreSheet complete(UUID orgId, UUID assessmentId, UUID batchId, CompleteRequest r) {
        SheetRef ref = open(orgId, assessmentId, batchId, AccessLevel.MANAGE);
        requireDraft(ref.row());
        checkVersion(ref.row(), r.version());
        List<AssessmentScore> entered = scores.findByAssessmentBatchId(ref.row().getId());
        if (ref.row().getAssessedOn() == null || entered.stream().noneMatch(AssessmentScore::hasValue)) {
            throw new BusinessRuleException("NOTHING_TO_COMPLETE", "Enter and save at least one score first.");
        }
        Map<UUID, AssessmentParameter> byId = parametersOf(ref.assessment());
        long missing = entered.stream()
                .filter(s -> s.hasValue() && s.getComment() == null)
                .filter(s -> byId.get(s.getParameterId()).getCommentRule() == CommentRule.MANDATORY)
                .count();
        if (missing > 0) {
            throw new BusinessRuleException("COMMENT_REQUIRED",
                    missing + (missing == 1 ? " score needs a comment" : " scores need a comment") + " before completing.");
        }
        ref.row().complete(ref.access().userId(), clock.now());
        assessmentBatches.flush();
        audit.record(orgId, ref.access().userId(), "ASSESSMENT_SCORES", ref.row().getId(), "COMPLETE",
                "scores=" + entered.size());
        return build(ref);
    }

    @Transactional
    public ScoreSheet reopen(UUID orgId, UUID assessmentId, UUID batchId, ReopenRequest r) {
        SheetRef ref = open(orgId, assessmentId, batchId, AccessLevel.MANAGE);
        if (!ref.access().allCenters()) {
            throw new ForbiddenException("Only head office can reopen completed scores.");
        }
        if (ref.row().getStatus() != ScoringStatus.COMPLETED) {
            throw new BusinessRuleException("WRONG_STATE", "Only completed scores can be reopened.");
        }
        checkVersion(ref.row(), r.version());
        ref.row().reopen(Text.clean(r.reason()));
        assessmentBatches.flush();
        audit.record(orgId, ref.access().userId(), "ASSESSMENT_SCORES", ref.row().getId(), "REOPEN", null);
        return build(ref);
    }

    // ---------------------------------------------------------------- shared with CSV import

    SheetRef open(UUID orgId, UUID assessmentId, UUID batchId, AccessLevel level) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, level);
        Assessment assessment = assessmentService.load(a, assessmentId);
        AssessmentBatch row = assessmentBatches.findByAssessmentIdAndBatchId(assessmentId, batchId)
                .orElseThrow(() -> new NotFoundException("Batch not found."));
        a.requireCenter(row.getCenterId());
        return new SheetRef(a, assessment, row);
    }

    static void requireDraft(AssessmentBatch row) {
        if (row.getStatus() != ScoringStatus.DRAFT) {
            throw new BusinessRuleException("WRONG_STATE", "These scores are completed. Reopen them to make changes.");
        }
    }

    void checkDate(Assessment assessment, LocalDate assessedOn) {
        if (!assessment.covers(assessedOn)) {
            throw new BusinessRuleException("DATE_OUTSIDE", "The assessment date must fall within the assessment's dates.");
        }
        if (assessedOn.isAfter(clock.today())) {
            throw new BusinessRuleException("DATE_IN_FUTURE", "Scores cannot be dated in the future.");
        }
    }

    /** Tests of the assessment by name, each with its parameters in test order. */
    List<GridTest> gridTests(Assessment assessment) {
        return tests.findAllById(assessment.getTestIds()).stream()
                .sorted(Comparator.comparing(AssessmentTest::getName, String.CASE_INSENSITIVE_ORDER))
                .map(t -> new GridTest(t.getId(), t.getName(),
                        parameters.findForTest(assessment.getOrganizationId(), t.getId()).stream()
                                .map(TestBankService::response).toList()))
                .toList();
    }

    /** Applies the listed cells, all or nothing: the first problem rolls the whole save back. */
    void write(SheetRef ref, List<CellRequest> cells) {
        if (cells.isEmpty()) {
            return;
        }
        UUID orgId = ref.access().organizationId();
        Map<UUID, AssessmentParameter> byId = parametersOf(ref.assessment());
        Set<UUID> roster = students.activeInBatch(orgId, ref.row().getBatchId()).stream()
                .map(Student::getId).collect(Collectors.toSet());
        Set<UUID> studentIds = cells.stream().map(CellRequest::studentId).collect(Collectors.toSet());
        Map<Key, AssessmentScore> existing = new HashMap<>();
        Set<UUID> scoredHere = new HashSet<>();
        Set<UUID> scoredElsewhere = new HashSet<>();
        for (AssessmentScore s : scores.findByAssessmentIdAndStudentIdIn(ref.assessment().getId(), studentIds)) {
            if (s.getAssessmentBatchId().equals(ref.row().getId())) {
                existing.put(new Key(s.getStudentId(), s.getParameterId()), s);
                scoredHere.add(s.getStudentId());
            } else {
                scoredElsewhere.add(s.getStudentId());
            }
        }

        Set<Key> seen = new HashSet<>();
        List<AssessmentScore> added = new ArrayList<>();
        List<AssessmentScore> cleared = new ArrayList<>();
        for (CellRequest c : cells) {
            AssessmentParameter p = byId.get(c.parameterId());
            if (p == null) {
                throw new NotFoundException("Parameter not found.");
            }
            if (!roster.contains(c.studentId()) && !scoredHere.contains(c.studentId())) {
                throw new NotFoundException("Student not found.");
            }
            Key key = new Key(c.studentId(), c.parameterId());
            if (!seen.add(key)) {
                throw new BusinessRuleException("DUPLICATE_CELL", "The same score was sent twice.");
            }
            String option = Text.clean(c.option());
            String comment = Text.clean(c.comment());
            AssessmentScore score = existing.get(key);
            if (c.value() == null && option == null && comment == null) {
                if (score != null) {
                    cleared.add(score);
                }
                continue;
            }
            if (!roster.contains(c.studentId())) {
                throw new BusinessRuleException("NOT_ON_ROSTER", "A student who has left the batch can only be cleared.");
            }
            if (scoredElsewhere.contains(c.studentId())) {
                throw new BusinessRuleException("SCORED_ELSEWHERE",
                        "A student was already scored in another batch of this assessment.");
            }
            checkValue(p, c.value(), option);
            if (score == null) {
                score = new AssessmentScore(ref.row(), orgId, c.studentId(), c.parameterId());
                added.add(score);
            }
            score.set(c.value(), option, comment);
        }
        scores.deleteAll(cleared);
        scores.saveAll(added);
        scores.flush();
    }

    // ---------------------------------------------------------------- internals

    private record Key(UUID studentId, UUID parameterId) {
    }

    private static void checkValue(AssessmentParameter p, BigDecimal value, String option) {
        boolean wrong = p.getScoreType() == ScoreType.NUMERIC
                ? option != null
                : value != null || (option != null && !p.getOptions().contains(option));
        if (wrong) {
            throw new BusinessRuleException("INVALID_VALUE", p.getScoreType() == ScoreType.NUMERIC
                    ? p.getName() + " takes a number."
                    : p.getName() + " takes one of its listed options.");
        }
    }

    private static void checkVersion(AssessmentBatch row, Long version) {
        if (!version.equals(row.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(AssessmentBatch.class, row.getId());
        }
    }

    private Map<UUID, AssessmentParameter> parametersOf(Assessment assessment) {
        return assessment.getTestIds().stream()
                .flatMap(testId -> parameters.findForTest(assessment.getOrganizationId(), testId).stream())
                .collect(Collectors.toMap(AssessmentParameter::getId, Function.identity(), (x, y) -> x));
    }

    private ScoreSheet build(SheetRef ref) {
        OrgAccess a = ref.access();
        Assessment x = ref.assessment();
        AssessmentBatch row = ref.row();
        Batch batch = batches.findByIdAndOrganizationId(row.getBatchId(), a.organizationId())
                .orElseThrow(() -> new NotFoundException("Batch not found."));
        String centerName = centers.findByIdIn(List.of(row.getCenterId())).stream()
                .map(Center::getName).findFirst().orElse("");

        Map<UUID, Student> people = new LinkedHashMap<>();
        students.activeInBatch(a.organizationId(), row.getBatchId()).forEach(s -> people.put(s.getId(), s));
        Set<UUID> roster = Set.copyOf(people.keySet());
        List<AssessmentScore> here = scores.findByAssessmentBatchId(row.getId());
        Set<UUID> gone = here.stream().map(AssessmentScore::getStudentId)
                .filter(id -> !roster.contains(id)).collect(Collectors.toSet());
        students.findAllById(gone).stream()
                .filter(s -> s.getOrganizationId().equals(a.organizationId()))
                .forEach(s -> people.put(s.getId(), s));
        Map<UUID, String> locked = lockedElsewhere(row, roster);

        Map<UUID, List<Cell>> cells = here.stream().collect(Collectors.groupingBy(AssessmentScore::getStudentId,
                Collectors.mapping(s -> new Cell(s.getParameterId(), s.getNumericValue(), s.getOptionLabel(),
                        s.getComment()), Collectors.toList())));
        List<GridStudent> grid = people.values().stream()
                .map(s -> new GridStudent(s.getId(), s.getStudentNo(), name(s), locked.get(s.getId()),
                        roster.contains(s.getId()), cells.getOrDefault(s.getId(), List.of())))
                .sorted(Comparator.comparing(GridStudent::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparingLong(GridStudent::studentNo))
                .toList();

        boolean manage = a.can(AppModule.ASSESSMENT, AccessLevel.MANAGE);
        return new ScoreSheet(x.getId(), x.getName(), x.getStartDate(), x.getEndDate(), row.getBatchId(),
                batch.getName(), centerName, row.getStatus(), row.getVersion(), row.getAssessedOn(),
                row.getReopenReason(), manage && row.getStatus() == ScoringStatus.DRAFT,
                manage && a.allCenters() && row.getStatus() == ScoringStatus.COMPLETED, gridTests(x), grid);
    }

    /** Students of this roster already scored in another batch of the assessment, with that batch's name. */
    private Map<UUID, String> lockedElsewhere(AssessmentBatch row, Collection<UUID> roster) {
        if (roster.isEmpty()) {
            return Map.of();
        }
        Map<UUID, UUID> rowOfStudent = new HashMap<>();
        scores.findByAssessmentIdAndStudentIdIn(row.getAssessmentId(), roster).stream()
                .filter(s -> !s.getAssessmentBatchId().equals(row.getId()))
                .forEach(s -> rowOfStudent.put(s.getStudentId(), s.getAssessmentBatchId()));
        if (rowOfStudent.isEmpty()) {
            return Map.of();
        }
        Map<UUID, UUID> batchOfRow = assessmentBatches.findAllById(new HashSet<>(rowOfStudent.values())).stream()
                .collect(Collectors.toMap(AssessmentBatch::getId, AssessmentBatch::getBatchId));
        Map<UUID, String> names = batches.findByIdIn(batchOfRow.values()).stream()
                .collect(Collectors.toMap(Batch::getId, Batch::getName));
        return rowOfStudent.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> names.get(batchOfRow.get(e.getValue()))));
    }

    static String name(Student s) {
        return s.getLastName() == null ? s.getFirstName() : s.getFirstName() + " " + s.getLastName();
    }
}
