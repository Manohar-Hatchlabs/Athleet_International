package com.athleet.academy.assessment.service;

import com.athleet.academy.assessment.domain.AssessmentScore;
import com.athleet.academy.assessment.domain.CommentRule;
import com.athleet.academy.assessment.domain.ScoreType;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterResponse;
import com.athleet.academy.assessment.dto.ScoringDtos.Cell;
import com.athleet.academy.assessment.dto.ScoringDtos.CellRequest;
import com.athleet.academy.assessment.dto.ScoringDtos.GridStudent;
import com.athleet.academy.assessment.dto.ScoringDtos.GridTest;
import com.athleet.academy.assessment.dto.ScoringDtos.ScoreSheet;
import com.athleet.academy.assessment.repository.AssessmentBatchRepository;
import com.athleet.academy.assessment.repository.AssessmentScoreRepository;
import com.athleet.academy.assessment.service.ScoreService.SheetRef;
import com.athleet.academy.attendance.service.AttendanceClock;
import com.athleet.academy.common.Csv;
import com.athleet.academy.common.CsvReader;
import com.athleet.academy.common.CsvUpload;
import com.athleet.academy.common.Text;
import com.athleet.academy.student.dto.StudentDtos.ImportError;
import com.athleet.academy.student.dto.StudentDtos.ImportResult;
import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.iam.domain.AccessLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Scores of one batch from a CSV file. The template lists the batch's students and what is already entered; a blank
 * cell leaves a score as it is. A check (dry run) and a real import run the same validation, and nothing is written
 * unless the whole file is right. Row contents are never logged and never returned.
 */
@Service
public class ScoreImportService {

    private static final String ID_HEADER = "Student ID";
    private static final String NAME_HEADER = "Student Name";
    private static final String COMMENT_SUFFIX = " [comment]";
    private static final int MAX_ROWS = 1000;
    private static final int MAX_FIELD = 600;
    private static final int MAX_COMMENT = 500;
    private static final int MAX_ERRORS = 200;
    private static final Pattern NUMBER = Pattern.compile("-?\\d{1,7}(\\.\\d{1,3})?");

    private final ScoreService scoreService;
    private final AssessmentScoreRepository scores;
    private final AssessmentBatchRepository assessmentBatches;
    private final AttendanceClock clock;
    private final AuditService audit;

    public ScoreImportService(ScoreService scoreService, AssessmentScoreRepository scores,
                              AssessmentBatchRepository assessmentBatches, AttendanceClock clock, AuditService audit) {
        this.scoreService = scoreService;
        this.scores = scores;
        this.assessmentBatches = assessmentBatches;
        this.clock = clock;
        this.audit = audit;
    }

    /** A column of the file: a parameter's value, or its comment. */
    private record Column(ParameterResponse parameter, boolean comment, String header) {
    }

    @Transactional(readOnly = true)
    public byte[] template(UUID orgId, UUID assessmentId, UUID batchId) {
        scoreService.open(orgId, assessmentId, batchId, AccessLevel.MANAGE);
        ScoreSheet sheet = scoreService.sheet(orgId, assessmentId, batchId);
        List<Column> columns = columns(sheet.tests());

        Csv csv = new Csv();
        List<String> header = new ArrayList<>(List.of(ID_HEADER, NAME_HEADER));
        columns.forEach(c -> header.add(Csv.text(c.header())));
        csv.line(header);
        for (GridStudent s : sheet.students()) {
            if (!s.onRoster() || s.lockedBy() != null) {
                continue;
            }
            Map<UUID, Cell> cells = s.cells().stream()
                    .collect(Collectors.toMap(Cell::parameterId, Function.identity()));
            List<String> row = new ArrayList<>(List.of(Long.toString(s.studentNo()), Csv.text(s.name())));
            for (Column c : columns) {
                var cell = cells.get(c.parameter().id());
                if (cell == null) {
                    row.add("");
                } else if (c.comment()) {
                    row.add(Csv.text(cell.comment()));
                } else if (cell.value() != null) {
                    row.add(cell.value().stripTrailingZeros().toPlainString());
                } else {
                    row.add(Csv.text(cell.option()));
                }
            }
            csv.line(row);
        }
        return csv.bytes();
    }

    @Transactional
    public ImportResult run(UUID orgId, UUID assessmentId, UUID batchId, MultipartFile file, LocalDate assessedOn,
                            boolean dryRun) {
        SheetRef ref = scoreService.open(orgId, assessmentId, batchId, AccessLevel.MANAGE);
        ScoreService.requireDraft(ref.row());
        scoreService.checkDate(ref.assessment(), assessedOn);
        ScoreSheet sheet = scoreService.sheet(orgId, assessmentId, batchId);
        List<Column> columns = columns(sheet.tests());

        List<List<String>> records = CsvReader.parse(CsvUpload.readText(file), MAX_ROWS + 1, columns.size() + 10, MAX_FIELD);
        if (records.isEmpty()) {
            throw new BusinessRuleException("INVALID_CSV", "The file is empty.");
        }
        List<ImportError> errors = new ArrayList<>();
        Map<Integer, Column> mapping = new HashMap<>();
        int idColumn = header(records.get(0), columns, mapping, errors);
        int rows = records.size() - 1;
        if (!errors.isEmpty()) {
            return new ImportResult(dryRun, rows, 0, errors.size() >= MAX_ERRORS, errors);
        }
        if (rows == 0) {
            throw new BusinessRuleException("INVALID_CSV", "The file has a header but no students.");
        }

        Map<Long, GridStudent> roster = sheet.students().stream().filter(GridStudent::onRoster)
                .collect(Collectors.toMap(GridStudent::studentNo, Function.identity()));
        Map<String, AssessmentScore> existing = scores.findByAssessmentBatchId(ref.row().getId()).stream()
                .collect(Collectors.toMap(s -> s.getStudentId() + ":" + s.getParameterId(), Function.identity()));
        Set<Long> seen = new HashSet<>();
        List<CellRequest> cells = new ArrayList<>();
        int students = 0;
        for (int r = 1; r < records.size(); r++) {
            int rowNo = r + 1;
            List<String> values = records.get(r);
            Map<Column, String> entered = new HashMap<>();
            mapping.forEach((i, c) -> {
                String v = i < values.size() ? Text.clean(Csv.unguard(values.get(i))) : null;
                if (v != null) {
                    entered.put(c, v);
                }
            });
            GridStudent student = student(rowNo, idColumn < values.size() ? Text.clean(values.get(idColumn)) : null,
                    roster, seen, errors);
            if (student == null || entered.isEmpty()) {
                continue;
            }
            if (student.lockedBy() != null) {
                add(errors, rowNo, ID_HEADER, "This student was already scored in another batch of this assessment.");
                continue;
            }
            boolean changed = false;
            for (GridTest test : sheet.tests()) {
                for (ParameterResponse p : test.parameters()) {
                    String value = null;
                    String comment = null;
                    String valueHeader = p.name();
                    for (Map.Entry<Column, String> e : entered.entrySet()) {
                        if (e.getKey().parameter().id().equals(p.id())) {
                            if (e.getKey().comment()) {
                                comment = e.getValue();
                            } else {
                                value = e.getValue();
                                valueHeader = e.getKey().header();
                            }
                        }
                    }
                    if (value == null && comment == null) {
                        continue;
                    }
                    AssessmentScore old = existing.get(student.studentId() + ":" + p.id());
                    BigDecimal number = old == null ? null : old.getNumericValue();
                    String option = old == null ? null : old.getOptionLabel();
                    if (value != null) {
                        if (p.scoreType() == ScoreType.NUMERIC) {
                            if (!NUMBER.matcher(value).matches()) {
                                add(errors, rowNo, valueHeader, "Enter a number with at most 3 decimals.");
                                continue;
                            }
                            number = new BigDecimal(value);
                        } else {
                            String typed = value;
                            option = p.options().stream().filter(o -> o.equalsIgnoreCase(typed)).findFirst().orElse(null);
                            if (option == null) {
                                add(errors, rowNo, valueHeader, "Use one of: " + String.join(", ", p.options()) + ".");
                                continue;
                            }
                        }
                    }
                    if (comment != null && (comment.length() > MAX_COMMENT || comment.indexOf('<') >= 0 || comment.indexOf('>') >= 0)) {
                        add(errors, rowNo, valueHeader + COMMENT_SUFFIX, "Use at most 500 characters, without < or >.");
                        continue;
                    }
                    String keptComment = comment != null ? comment : (old == null ? null : old.getComment());
                    cells.add(new CellRequest(student.studentId(), p.id(), number, option, keptComment));
                    changed = true;
                }
            }
            if (changed) {
                students++;
            }
        }
        boolean truncated = errors.size() >= MAX_ERRORS;
        if (!errors.isEmpty()) {
            return new ImportResult(dryRun, rows, 0, truncated, errors);
        }
        if (cells.isEmpty()) {
            throw new BusinessRuleException("INVALID_CSV", "The file has no scores to import.");
        }
        if (dryRun) {
            return new ImportResult(true, rows, 0, false, errors);
        }
        scoreService.write(ref, cells);
        ref.row().saved(assessedOn, ref.access().userId(), clock.now());
        assessmentBatches.flush();
        audit.record(orgId, ref.access().userId(), "ASSESSMENT_SCORES", ref.row().getId(), "IMPORT",
                "cells=" + cells.size());
        return new ImportResult(false, rows, students, false, List.of());
    }

    // ---------------------------------------------------------------- columns

    /**
     * One column per parameter, followed by a comment column where a comment is mandatory. Parameters of different tests
     * that share a name are told apart by the test's name. A comment column may be added for any parameter.
     */
    private static List<Column> columns(List<GridTest> tests) {
        Map<String, Long> names = tests.stream().flatMap(t -> t.parameters().stream())
                .collect(Collectors.groupingBy(p -> p.name().toLowerCase(Locale.ROOT), Collectors.counting()));
        Set<String> used = new HashSet<>(List.of(ID_HEADER.toLowerCase(Locale.ROOT), NAME_HEADER.toLowerCase(Locale.ROOT)));
        List<Column> columns = new ArrayList<>();
        for (GridTest t : tests) {
            for (ParameterResponse p : t.parameters()) {
                String base = names.get(p.name().toLowerCase(Locale.ROOT)) > 1 ? t.name() + ": " + p.name() : p.name();
                String header = base;
                for (int n = 2; !used.add(header.toLowerCase(Locale.ROOT)); n++) {
                    header = base + " [" + n + "]";
                }
                columns.add(new Column(p, false, header));
                if (p.commentRule() == CommentRule.MANDATORY) {
                    columns.add(new Column(p, true, header + COMMENT_SUFFIX));
                }
            }
        }
        return columns;
    }

    /** Fills {@code mapping} from file column to parameter column and returns the index of the student id column. */
    private static int header(List<String> header, List<Column> columns, Map<Integer, Column> mapping,
                              List<ImportError> errors) {
        Map<String, Column> known = new HashMap<>();
        for (Column c : columns) {
            known.put(c.header().toLowerCase(Locale.ROOT), c);
            if (!c.comment()) {
                known.putIfAbsent((c.header() + COMMENT_SUFFIX).toLowerCase(Locale.ROOT),
                        new Column(c.parameter(), true, c.header() + COMMENT_SUFFIX));
            }
        }
        int idColumn = -1;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < header.size(); i++) {
            String h = Csv.unguard(header.get(i).trim()).trim();
            String key = h.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                add(errors, 1, "Column " + (i + 1), "This column appears twice.");
            } else if (key.equals(ID_HEADER.toLowerCase(Locale.ROOT))) {
                idColumn = i;
            } else if (!key.equals(NAME_HEADER.toLowerCase(Locale.ROOT))) {
                Column c = known.get(key);
                if (c == null) {
                    add(errors, 1, "Column " + (i + 1), "Unknown column. Use the template.");
                } else {
                    mapping.put(i, c);
                }
            }
        }
        if (idColumn < 0) {
            add(errors, 1, ID_HEADER, "This column is missing. Use the template.");
        } else if (mapping.isEmpty() && errors.isEmpty()) {
            add(errors, 1, "Row", "The file has no parameter columns. Use the template.");
        }
        return idColumn;
    }

    private static GridStudent student(int row, String text, Map<Long, GridStudent> roster, Set<Long> seen,
                                       List<ImportError> errors) {
        if (text == null || !text.matches("\\d{1,18}")) {
            add(errors, row, ID_HEADER, "Enter the student's ID number.");
            return null;
        }
        long number = Long.parseLong(text);
        GridStudent s = roster.get(number);
        if (s == null) {
            add(errors, row, ID_HEADER, "No active student of this batch has this ID.");
        } else if (!seen.add(number)) {
            add(errors, row, ID_HEADER, "This student appears twice in the file.");
            return null;
        }
        return s;
    }

    private static void add(List<ImportError> errors, int row, String column, String message) {
        if (errors.size() < MAX_ERRORS) {
            errors.add(new ImportError(row, column, message));
        }
    }
}
