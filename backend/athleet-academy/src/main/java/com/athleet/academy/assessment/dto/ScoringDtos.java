package com.athleet.academy.assessment.dto;

import com.athleet.academy.assessment.domain.AssessmentFrequency;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.domain.ScoringStatus;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Assessments (a run of tests over batches) and their score sheets. */
public final class ScoringDtos {

    private static final String NAME = "^[\\p{L}\\p{N} .,'&()/#:+%-]*$";
    private static final String PLAIN = "^[^<>]*$";
    private static final String BAD = "contains invalid characters";

    private ScoringDtos() {
    }

    // ---------------------------------------------------------------- assessments

    public record AssessmentRequest(
            @NotBlank @Size(max = 120) @Pattern(regexp = NAME, message = BAD) String name,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull AssessmentFrequency frequency,
            @NotEmpty @Size(max = 20) Set<@NotNull UUID> testIds,
            @NotEmpty @Size(max = 100) Set<@NotNull UUID> batchIds,
            @Size(max = 50) Set<@NotNull UUID> staffUserIds) {
    }

    public record Ref(UUID id, String name) {
    }

    /** List filter: everything, assessments with a batch still open, or fully completed ones. */
    public enum Progress {
        ALL, OPEN, COMPLETED
    }

    public record AssessmentSummary(UUID id, String name, LocalDate startDate, LocalDate endDate,
                                    AssessmentFrequency frequency, List<String> tests, int batches,
                                    int batchesCompleted, int students, int studentsAssessed, boolean canEdit) {
    }

    public record BatchProgress(UUID batchId, String batchName, UUID centerId, String centerName, ScoringStatus status,
                                boolean started, LocalDate assessedOn, int students, int studentsAssessed) {
    }

    /** {@code students} and {@code studentsAssessed} count each player once, even one who is in two batches. */
    public record AssessmentDetail(UUID id, String name, LocalDate startDate, LocalDate endDate,
                                   AssessmentFrequency frequency, List<Ref> tests, List<BatchProgress> batches,
                                   List<Ref> staff, int students, int studentsAssessed, boolean canEdit,
                                   boolean hasScores) {
    }

    public record TestOption(UUID id, String name, long parameterCount) {
    }

    public record BatchOption(UUID id, String name, long students) {
    }

    public record ClassOption(UUID id, String name, List<BatchOption> batches) {
    }

    /** What the caller may put into a new assessment. */
    public record SetupOptions(List<TestOption> tests, List<ClassOption> classes, List<Ref> staff) {
    }

    // ---------------------------------------------------------------- score sheet

    public record GridTest(UUID id, String name, List<ParameterResponse> parameters) {
    }

    public record Cell(UUID parameterId, BigDecimal value, String option, String comment) {
    }

    /**
     * @param lockedBy   batch in which this student was already scored; their row is read only here
     * @param onRoster   false for a student who has left the batch since they were scored
     */
    public record GridStudent(UUID studentId, long studentNo, String name, String lockedBy, boolean onRoster,
                              List<Cell> cells) {
    }

    public record ScoreSheet(UUID assessmentId, String assessmentName, LocalDate startDate, LocalDate endDate,
                             UUID batchId, String batchName, String centerName, ScoringStatus status, long version,
                             LocalDate assessedOn, String reopenReason, boolean editable, boolean canReopen,
                             List<GridTest> tests, List<GridStudent> students) {
    }

    /** A cell with no value, option or comment clears what was there. */
    public record CellRequest(
            @NotNull UUID studentId,
            @NotNull UUID parameterId,
            @Digits(integer = 7, fraction = 3) BigDecimal value,
            @Size(max = 60) String option,
            @Size(max = 500) @Pattern(regexp = PLAIN, message = BAD) String comment) {
    }

    /** Only the cells listed change. */
    public record SaveScoresRequest(
            @NotNull Long version,
            @NotNull LocalDate assessedOn,
            @NotNull @Size(max = 5000) List<@NotNull @Valid CellRequest> cells) {
    }

    public record CompleteRequest(@NotNull Long version) {
    }

    public record ReopenRequest(@NotNull Long version, @NotBlank @Size(min = 3, max = 500) @Pattern(regexp = PLAIN, message = BAD) String reason) {
    }

    // ---------------------------------------------------------------- one student's results

    /** How a result compares with the student's previous one on the same parameter. */
    public enum Trend {
        BETTER, WORSE, SAME
    }

    public record StudentResult(UUID parameterId, String testName, String parameterName, String area, String unit,
                                ScoreType scoreType, BigDecimal value, String option, String comment,
                                BigDecimal previousValue, String previousOption, LocalDate previousOn, Trend trend,
                                Integer grade) {
    }

    public record StudentAssessment(UUID assessmentId, String assessmentName, String batchName, LocalDate assessedOn,
                                    List<StudentResult> results) {
    }
}
