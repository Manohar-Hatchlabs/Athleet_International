package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.Assessment;
import com.athleet.academy.assessment.domain.AssessmentBatch;
import com.athleet.academy.assessment.domain.AssessmentParameter;
import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.dto.ReportDtos.Leaderboard;
import com.athleet.academy.assessment.dto.ReportDtos.LeaderboardRow;
import com.athleet.academy.assessment.repository.AssessmentParameterRepository;
import com.athleet.academy.assessment.repository.ReportQueries;
import com.athleet.academy.assessment.repository.ReportQueries.Person;
import com.athleet.academy.assessment.repository.ReportQueries.Placing;
import com.athleet.academy.assessment.repository.ReportQueries.Scope;
import com.athleet.academy.assessment.repository.ReportQueries.Standing;
import com.athleet.academy.common.AgeBand;
import com.athleet.academy.student.domain.Gender;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.common.paging.PageResponse;
import com.athleet.core.common.paging.Pages;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Students of an assessment ranked on one parameter, or overall. Ranks and percentiles are worked out within the
 * chosen group, so filtering to a batch ranks that batch.
 */
@Service
public class LeaderboardService {

    /** Narrows a leaderboard; every part is optional. */
    public record Group(UUID centerId, UUID batchId, Gender gender, AgeBand ageBand) {
    }

    private final AccessService access;
    private final AssessmentService assessmentService;
    private final ReportService reports;
    private final AssessmentParameterRepository parameters;
    private final ReportQueries queries;

    public LeaderboardService(AccessService access, AssessmentService assessmentService, ReportService reports,
                              AssessmentParameterRepository parameters, ReportQueries queries) {
        this.access = access;
        this.assessmentService = assessmentService;
        this.reports = reports;
        this.parameters = parameters;
        this.queries = queries;
    }

    @Transactional(readOnly = true)
    public Leaderboard parameter(UUID orgId, UUID assessmentId, UUID parameterId, Group group, int page, int size) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.VIEW);
        Assessment assessment = assessmentService.load(a, assessmentId);
        AssessmentParameter p = parameters.findById(parameterId)
                .filter(x -> x.getOrganizationId().equals(orgId) && assessment.getTestIds().contains(x.getTestId()))
                .orElseThrow(() -> new NotFoundException("Parameter not found."));
        if (p.getBetterWhen() == BetterWhen.NOT_RANKED) {
            throw new BusinessRuleException("NOT_RANKED", p.getName() + " is not ranked.");
        }
        Scope scope = scope(a, assessmentId, group);
        Pageable bounds = Pages.of(page, size, null, Map.of(), Sort.unsorted());
        List<LeaderboardRow> rows = queries
                .parameterLeaderboard(scope, parameterId, bounds.getPageSize(), bounds.getOffset())
                .stream().map(LeaderboardService::row).toList();
        return new Leaderboard(1, new PageResponse<>(rows, bounds.getPageNumber(), bounds.getPageSize(),
                queries.countParameterLeaderboard(scope, parameterId)));
    }

    /** The average of each student's percentiles over the numeric, ranked parameters (of one test, if given). */
    @Transactional(readOnly = true)
    public Leaderboard overall(UUID orgId, UUID assessmentId, UUID testId, Group group, int page, int size) {
        OrgAccess a = access.require(orgId, AppModule.ASSESSMENT, AccessLevel.VIEW);
        Assessment assessment = assessmentService.load(a, assessmentId);
        if (testId != null && !assessment.getTestIds().contains(testId)) {
            throw new NotFoundException("Test not found.");
        }
        Scope scope = scope(a, assessmentId, group);
        Pageable bounds = Pages.of(page, size, null, Map.of(), Sort.unsorted());
        List<LeaderboardRow> rows = queries.overallLeaderboard(scope, testId, bounds.getPageSize(), bounds.getOffset())
                .stream().map(LeaderboardService::row).toList();
        long ranked = assessment.getTestIds().stream()
                .filter(id -> testId == null || id.equals(testId))
                .flatMap(id -> parameters.findForTest(orgId, id).stream())
                .filter(p -> p.getScoreType() == ScoreType.NUMERIC && p.getBetterWhen() != BetterWhen.NOT_RANKED)
                .count();
        return new Leaderboard((int) ranked, new PageResponse<>(rows, bounds.getPageNumber(), bounds.getPageSize(),
                queries.countOverallLeaderboard(scope, testId)));
    }

    private Scope scope(OrgAccess a, UUID assessmentId, Group g) {
        List<AssessmentBatch> rows = reports.rows(a, assessmentId);
        return Scope.assessment(a.organizationId(), assessmentId, ReportService.checkCenter(a, rows, g.centerId()),
                ReportService.checkBatch(rows, g.batchId()), g.gender(), g.ageBand());
    }

    private static LeaderboardRow row(Placing x) {
        Person p = x.person();
        return new LeaderboardRow(x.rank(), p.studentId(), p.studentNo(), p.name(), p.centerName(), p.batchName(),
                p.gender(), p.age(), x.value(), x.option(), x.grade(), null, null, null);
    }

    static LeaderboardRow row(Standing x) {
        Person p = x.person();
        return new LeaderboardRow(x.rank(), p.studentId(), p.studentNo(), p.name(), p.centerName(), p.batchName(),
                p.gender(), p.age(), null, null, null, x.score(), x.counted(), x.averageGrade());
    }
}
