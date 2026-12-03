package com.athleet.academy.assessment.dto;

import com.athleet.academy.assessment.domain.AssessmentFrequency;
import com.athleet.academy.assessment.domain.BetterWhen;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.dto.ScoringDtos.Ref;
import com.athleet.academy.student.domain.Gender;
import com.athleet.core.common.paging.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Reports, leaderboards, norms and the performance dashboard. Everything counts completed score sheets only. */
public final class ReportDtos {

    private ReportDtos() {
    }

    // ---------------------------------------------------------------- reports

    /**
     * @param students           everyone in the assessment's batches (the attendees)
     * @param studentsAssessed   those with a result on a completed sheet
     * @param gradableParameters numeric, ranked parameters of its tests; {@code parametersWithNorms} of them have bands
     */
    public record ReportBlock(UUID id, String name, LocalDate startDate, LocalDate endDate,
                              AssessmentFrequency frequency, List<String> tests, LocalDate assessedFrom,
                              LocalDate assessedTo, int students, int studentsAssessed, int staff, int batches,
                              int batchesCompleted, boolean showOnHome, boolean canSetHome, long gradableParameters,
                              long parametersWithNorms) {
    }

    public record ReportBatch(UUID id, String name, UUID centerId) {
    }

    /** A parameter of the report, with its figures over the chosen group. */
    public record ReportParameter(UUID id, UUID testId, String testName, String name, String area, String unit,
                                  ScoreType scoreType, BetterWhen betterWhen, long assessed, BigDecimal average,
                                  BigDecimal lowest, BigDecimal highest, BigDecimal averageGrade) {
    }

    public record ReportCell(UUID parameterId, BigDecimal value, String option, String comment, Integer grade) {
    }

    public record ReportStudent(UUID studentId, long studentNo, String name, String centerName, String batchName,
                                Gender gender, Integer age, LocalDate assessedOn, List<ReportCell> cells) {
    }

    /** Classes and batches are those with a completed sheet, for the filters. */
    public record Report(ReportBlock assessment, List<Ref> tests, List<Ref> classes, List<ReportBatch> batches,
                         List<ReportParameter> parameters, PageResponse<ReportStudent> students) {
    }

    public record HomeRequest(@NotNull Boolean show) {
    }

    // ---------------------------------------------------------------- leaderboards

    /** On one parameter: value or option, and grade. Overall: score, parameters counted and average grade. */
    public record LeaderboardRow(long rank, UUID studentId, long studentNo, String name, String centerName,
                                 String batchName, Gender gender, Integer age, BigDecimal value, String option,
                                 Integer grade, BigDecimal score, Long counted, BigDecimal averageGrade) {
    }

    /** @param parameters how many parameters the ranking covers */
    public record Leaderboard(int parameters, PageResponse<LeaderboardRow> entries) {
    }

    // ---------------------------------------------------------------- norms

    /** The result needed for grades 2 to 5; gender null applies to any. */
    public record NormBand(
            Gender gender,
            @NotNull @Min(3) @Max(99) Integer ageFrom,
            @NotNull @Min(3) @Max(99) Integer ageTo,
            @NotNull @Digits(integer = 7, fraction = 3) BigDecimal grade2,
            @NotNull @Digits(integer = 7, fraction = 3) BigDecimal grade3,
            @NotNull @Digits(integer = 7, fraction = 3) BigDecimal grade4,
            @NotNull @Digits(integer = 7, fraction = 3) BigDecimal grade5) {
    }

    public record NormsRequest(@NotNull @Size(max = 100) List<@NotNull @Valid NormBand> bands) {
    }

    public record NormParameter(UUID id, String name, String area, String unit, BetterWhen betterWhen,
                                List<NormBand> bands) {
    }

    public record NormTest(UUID id, String name, List<NormParameter> parameters) {
    }

    public record NormSheet(boolean canEdit, List<NormTest> tests) {
    }

    // ---------------------------------------------------------------- dashboard

    public record AreaGradeRow(String area, long students, BigDecimal averageGrade) {
    }

    public record ClassCompletion(UUID id, String name, long active, long assessed, int coverage) {
    }

    public record HomeBoard(UUID assessmentId, String name, LocalDate endDate, List<LeaderboardRow> top) {
    }

    /** {@code coverage} is the share of today's active students with a result in the period. */
    public record Performance(long assessmentsCompleted, long sheetsCompleted, long studentsAssessed,
                              long activeStudents, long activeAssessed, int coverage, List<AreaGradeRow> areas,
                              List<LeaderboardRow> top, List<ClassCompletion> classes, List<HomeBoard> home) {
    }
}
