package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.Assessment;
import com.athleet.academy.assessment.domain.AssessmentBatch;
import com.athleet.academy.assessment.domain.AssessmentParameter;
import com.athleet.academy.assessment.domain.AssessmentScore;
import com.athleet.academy.assessment.domain.AssessmentTest;
import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.dto.ScoringDtos.StudentAssessment;
import com.athleet.academy.assessment.dto.ScoringDtos.StudentResult;
import com.athleet.academy.assessment.dto.ScoringDtos.Trend;
import com.athleet.academy.assessment.repository.AssessmentBatchRepository;
import com.athleet.academy.assessment.repository.AssessmentParameterRepository;
import com.athleet.academy.assessment.repository.AssessmentRepository;
import com.athleet.academy.assessment.repository.AssessmentScoreRepository;
import com.athleet.academy.assessment.repository.AssessmentTestRepository;
import com.athleet.academy.assessment.repository.ReportQueries;
import com.athleet.academy.assessment.repository.ReportQueries.CellRow;
import com.athleet.academy.assessment.repository.ReportQueries.Scope;
import com.athleet.academy.center.domain.Batch;
import com.athleet.academy.center.repository.BatchRepository;
import com.athleet.academy.student.domain.Student;
import com.athleet.academy.student.repository.StudentRepository;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** One student's results from completed score sheets, each set against their previous result on the same parameter. */
@Service
public class StudentAssessmentService {

    private final AccessService access;
    private final StudentRepository students;
    private final AssessmentRepository assessments;
    private final AssessmentBatchRepository assessmentBatches;
    private final AssessmentScoreRepository scores;
    private final AssessmentParameterRepository parameters;
    private final AssessmentTestRepository tests;
    private final BatchRepository batches;
    private final ReportQueries queries;

    public StudentAssessmentService(AccessService access, StudentRepository students, AssessmentRepository assessments,
                                    AssessmentBatchRepository assessmentBatches, AssessmentScoreRepository scores,
                                    AssessmentParameterRepository parameters, AssessmentTestRepository tests,
                                    BatchRepository batches, ReportQueries queries) {
        this.access = access;
        this.students = students;
        this.assessments = assessments;
        this.assessmentBatches = assessmentBatches;
        this.scores = scores;
        this.parameters = parameters;
        this.tests = tests;
        this.batches = batches;
        this.queries = queries;
    }

    /** Newest first. */
    @Transactional(readOnly = true)
    public List<StudentAssessment> results(UUID orgId, UUID studentId) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.VIEW);
        Student student = students.findByIdAndOrganizationId(studentId, orgId)
                .orElseThrow(() -> new NotFoundException("Student not found."));
        a.requireCenter(student.getCenterId());

        List<AssessmentScore> found = scores.completedForStudent(orgId, studentId);
        if (found.isEmpty()) {
            return List.of();
        }
        Map<String, Integer> grades = queries.cells(Scope.student(orgId, studentId)).stream()
                .filter(c -> c.grade() != null)
                .collect(Collectors.toMap(c -> c.assessmentId() + ":" + c.parameterId(), CellRow::grade));
        Map<UUID, AssessmentBatch> rows = assessmentBatches
                .findAllById(found.stream().map(AssessmentScore::getAssessmentBatchId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AssessmentBatch::getId, Function.identity()));
        Map<UUID, Assessment> runs = assessments
                .findByOrganizationIdAndIdIn(orgId, found.stream().map(AssessmentScore::getAssessmentId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Assessment::getId, Function.identity()));
        Map<UUID, AssessmentParameter> measured = parameters
                .findAllById(found.stream().map(AssessmentScore::getParameterId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AssessmentParameter::getId, Function.identity()));
        Map<UUID, String> testNames = tests
                .findAllById(measured.values().stream().map(AssessmentParameter::getTestId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(AssessmentTest::getId, AssessmentTest::getName));
        Map<UUID, String> batchNames = batches
                .findByIdIn(rows.values().stream().map(AssessmentBatch::getBatchId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Batch::getId, Batch::getName));

        // Oldest first, so that each result can look back at the one before it.
        Comparator<AssessmentScore> chronological = Comparator
                .comparing((AssessmentScore s) -> rows.get(s.getAssessmentBatchId()).getAssessedOn())
                .thenComparing(s -> runs.get(s.getAssessmentId()).getStartDate())
                .thenComparing(s -> rows.get(s.getAssessmentBatchId()).getCreatedAt());
        List<AssessmentScore> ordered = found.stream().sorted(chronological).toList();

        Map<UUID, AssessmentScore> latest = new HashMap<>();
        Map<UUID, List<AssessmentScore>> byRow = new LinkedHashMap<>();
        Map<UUID, StudentResult> results = new HashMap<>();
        for (AssessmentScore s : ordered) {
            AssessmentParameter p = measured.get(s.getParameterId());
            AssessmentScore previous = latest.get(p.getId());
            results.put(s.getId(), new StudentResult(p.getId(), testNames.get(p.getTestId()), p.getName(), p.getArea(),
                    p.getUnit(), p.getScoreType(), s.getNumericValue(), s.getOptionLabel(), s.getComment(),
                    previous == null ? null : previous.getNumericValue(),
                    previous == null ? null : previous.getOptionLabel(),
                    previous == null ? null : rows.get(previous.getAssessmentBatchId()).getAssessedOn(),
                    previous == null ? null : trend(p, previous, s),
                    grades.get(s.getAssessmentId() + ":" + s.getParameterId())));
            if (s.hasValue()) {
                latest.put(p.getId(), s);
            }
            byRow.computeIfAbsent(s.getAssessmentBatchId(), k -> new ArrayList<>()).add(s);
        }

        List<StudentAssessment> out = new ArrayList<>();
        byRow.forEach((rowId, list) -> {
            AssessmentBatch row = rows.get(rowId);
            Assessment run = runs.get(row.getAssessmentId());
            out.add(0, new StudentAssessment(run.getId(), run.getName(), batchNames.get(row.getBatchId()), row.getAssessedOn(),
                    list.stream()
                            .sorted(Comparator
                                    .comparing((AssessmentScore s) -> testNames.get(measured.get(s.getParameterId()).getTestId()),
                                            String.CASE_INSENSITIVE_ORDER)
                                    .thenComparingInt(s -> measured.get(s.getParameterId()).getDisplayOrder()))
                            .map(s -> results.get(s.getId()))
                            .toList()));
        });
        return out;
    }

    /** Null when the parameter is not ranked or either result has no value to compare. */
    private static Trend trend(AssessmentParameter p, AssessmentScore previous, AssessmentScore current) {
        if (p.getBetterWhen() == BetterWhen.NOT_RANKED || !previous.hasValue() || !current.hasValue()) {
            return null;
        }
        int change;
        if (p.getScoreType() == ScoreType.NUMERIC) {
            change = current.getNumericValue().compareTo(previous.getNumericValue());
        } else {
            int before = p.getOptions().indexOf(previous.getOptionLabel());
            int after = p.getOptions().indexOf(current.getOptionLabel());
            if (before < 0 || after < 0) {
                return null;
            }
            change = Integer.compare(after, before);
        }
        if (change == 0) {
            return Trend.SAME;
        }
        return (change > 0) == (p.getBetterWhen() == BetterWhen.HIGHER) ? Trend.BETTER : Trend.WORSE;
    }
}
